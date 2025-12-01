package com.Plateful.Plateful.modules.platefuladmin.service;

import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.auth.domain.port.PasswordHasherPort;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.platefuladmin.dto.CreateAdminForBranchRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.CreateRestaurantWithSuperAdminRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.RestaurantWithSuperAdminResponse;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Plateful Internal Admin Service
 * Only active in "plateful-admin" profile
 * Handles creation of restaurants and superadmins
 */
@Service
@Profile("plateful-admin")
public class PlatefulAdminServiceImpl implements PlatefulAdminService {

    private static final Logger logger = LoggerFactory.getLogger(PlatefulAdminServiceImpl.class);

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepositoryPort userRepository;

    @Autowired
    private PasswordHasherPort passwordHasher;

    @Autowired
    private BranchRepositoryPort branchRepository;

    /**
     * Create a restaurant with exactly one superadmin
     * Enforces 1-to-1 relationship: Restaurant ↔ Superadmin
     */
    @Override
    @Transactional
    public RestaurantWithSuperAdminResponse createRestaurantWithSuperAdmin(CreateRestaurantWithSuperAdminRequest request) {
        String normalizedEmail = request.getSuperadminEmail().trim().toLowerCase();

        // Validate superadmin email is not already in use
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("A user with email " + normalizedEmail + " already exists");
        }

        // Validate superadmin email does not already have a restaurantId (multi-restaurant prevention)
        userRepository.findByEmail(normalizedEmail).ifPresent(existingUser -> {
            if (existingUser.getRestaurantId() != null) {
                throw new BadRequestException("User with email " + normalizedEmail + 
                    " already has a restaurant assigned. Superadmins can only own one restaurant.");
            }
        });

        // Create superadmin user first
        User superadmin = new User();
        superadmin.setId(System.currentTimeMillis());
        superadmin.setEmail(normalizedEmail);
        superadmin.setPasswordHash(passwordHasher.encode(request.getSuperadminPassword()));
        superadmin.setRole("ROLE_SUPERADMIN");
        // restaurantId will be set after restaurant is created
        superadmin.setRestaurantId(null);
        superadmin.setBranchId(null); // SUPERADMIN doesn't have branchId

        superadmin = userRepository.save(superadmin);
        logger.info("Created superadmin user: email={}, userId={}", normalizedEmail, superadmin.getId());

        // Create restaurant with ownerUserId pointing to superadmin
        Restaurant restaurant = new Restaurant();
        restaurant.setId(System.currentTimeMillis());
        restaurant.setName(request.getRestaurantName());
        restaurant.setOwnerUserId(superadmin.getId()); // 1-to-1: restaurant owner is superadmin
        restaurant.setTimezone(request.getTimezone());
        restaurant.setCurrency(request.getCurrency());
        restaurant.setSettingsJson(request.getSettingsJson());

        restaurant = restaurantRepository.save(restaurant);
        logger.info("Created restaurant: id={}, name={}, ownerUserId={}", 
            restaurant.getId(), restaurant.getName(), restaurant.getOwnerUserId());

        // Update superadmin with restaurantId (enforce 1-to-1 relationship)
        superadmin.setRestaurantId(restaurant.getId());
        userRepository.save(superadmin);
        logger.info("Assigned restaurantId={} to superadmin userId={}", restaurant.getId(), superadmin.getId());

        // VALIDATION: Ensure 1-to-1 relationship
        // Verify no other superadmin has this restaurantId
        final Long restaurantId = restaurant.getId(); // Make final for lambda
        final Long superadminId = superadmin.getId(); // Make final for lambda
        userRepository.findAll().stream()
            .filter(u -> "ROLE_SUPERADMIN".equals(u.getRole()))
            .filter(u -> restaurantId.equals(u.getRestaurantId()))
            .filter(u -> !superadminId.equals(u.getId()))
            .findAny()
            .ifPresent(conflict -> {
                throw new BadRequestException(
                    "Restaurant already has a superadmin assigned. Violation of 1-to-1 relationship.");
            });

        return new RestaurantWithSuperAdminResponse(
            restaurant.getId(),
            restaurant.getName(),
            superadmin.getId(),
            superadmin.getEmail()
        );
    }

    /**
     * Create an admin user for a specific branch
     * Validates branch exists and belongs to a restaurant
     */
    @Override
    @Transactional
    public Long createAdminForBranch(CreateAdminForBranchRequest request) {
        String normalizedEmail = request.getAdminEmail().trim().toLowerCase();

        // Validate admin email is not already in use
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("A user with email " + normalizedEmail + " already exists");
        }

        // Find branch
        Branch branch = branchRepository.findById(request.getBranchId())
            .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId()));

        // Validate branch has a restaurant
        if (branch.getRestaurantId() == null) {
            throw new BadRequestException("Branch must belong to a restaurant");
        }

        // Create admin user
        User admin = new User();
        admin.setId(System.currentTimeMillis());
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordHasher.encode(request.getAdminPassword()));
        admin.setRole("ROLE_ADMIN");
        admin.setRestaurantId(branch.getRestaurantId()); // Admin belongs to branch's restaurant
        admin.setBranchId(branch.getId()); // Admin is tied to this branch

        admin = userRepository.save(admin);
        logger.info("Created admin user: email={}, userId={}, restaurantId={}, branchId={}", 
            normalizedEmail, admin.getId(), admin.getRestaurantId(), admin.getBranchId());

        // Optionally assign admin to branch if not already assigned
        if (branch.getAdminUserId() == null) {
            branch.setAdminUserId(admin.getId());
            branchRepository.save(branch);
            logger.info("Assigned admin userId={} to branchId={}", admin.getId(), branch.getId());
        }

        return admin.getId();
    }
}

