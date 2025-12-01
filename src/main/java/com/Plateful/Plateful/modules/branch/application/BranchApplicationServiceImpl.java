package com.Plateful.Plateful.modules.branch.application;

import com.Plateful.Plateful.dto.BranchDTO;
import com.Plateful.Plateful.dto.CreateBranchRequest;
import com.Plateful.Plateful.dto.UpdateBranchRequest;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BranchApplicationServiceImpl implements BranchApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(BranchApplicationServiceImpl.class);

    @Autowired
    private BranchRepositoryPort branchRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserRepositoryPort userRepository;

    private boolean isSuperAdmin(String role) {
        return "ROLE_SUPERADMIN".equals(role);
    }

    @Override
    public BranchDTO createBranch(CreateBranchRequest request, String requesterRole, Long requesterRestaurantId) {
        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can create branches");
        }

        // Verify restaurant exists and belongs to requester
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // MULTI-TENANT RULE: Verify superadmin owns this restaurant (1-to-1
        // relationship)
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
        }

        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            throw new BadRequestException("Cannot create branch - ownership verification failed");
        }

        Branch branch = new Branch();
        branch.setName(request.getName());
        branch.setRestaurantId(request.getRestaurantId());
        branch.setAdminUserId(request.getAdminUserId()); // Can be null initially

        // If adminUserId is provided, verify it's an ADMIN
        if (request.getAdminUserId() != null) {
            User admin = userRepository.findAll().stream()
                    .filter(u -> request.getAdminUserId().equals(u.getId()) && "ROLE_ADMIN".equals(u.getRole()))
                    .findFirst()
                    .orElse(null);

            if (admin == null) {
                throw new BadRequestException("Admin user not found or does not have ROLE_ADMIN");
            }
        }

        branch = branchRepository.save(branch);
        return toDTO(branch);
    }

    @Override
    public BranchDTO getBranch(Long branchId, String requesterRole, Long requesterRestaurantId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        // MULTI-TENANT VALIDATION: Tenant isolation
        if (isSuperAdmin(requesterRole)) {
            // Superadmin can only see branches from their restaurant
            Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
            if (currentUserId == null) {
                throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
            }

            Restaurant restaurant = restaurantRepository.findById(branch.getRestaurantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

            if (!restaurant.getOwnerUserId().equals(currentUserId)) {
                throw new ResourceNotFoundException("Branch not found");
            }
        } else if ("ROLE_ADMIN".equals(requesterRole)) {
            // ADMIN can see their own branch (read-only)
            // Branch access will be validated by checking requester's branchId
            // For now, ensure it's from the same restaurant
            if (requesterRestaurantId != null && !requesterRestaurantId.equals(branch.getRestaurantId())) {
                throw new ResourceNotFoundException("Branch not found");
            }
        } else {
            throw new BadRequestException("Not allowed to view branches");
        }

        return toDTO(branch);
    }

    @Override
    public List<BranchDTO> listBranches(Long restaurantId, String requesterRole, Long requesterRestaurantId) {
        // MULTI-TENANT VALIDATION: Tenant isolation
        if (isSuperAdmin(requesterRole)) {
            // Superadmin can only see branches from their restaurant
            Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
            if (currentUserId == null) {
                throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
            }

            // Find restaurant by ownerUserId to ensure superadmin only sees their own
            // restaurant
            Restaurant restaurant = restaurantRepository.findByOwnerUserId(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

            restaurantId = restaurant.getId(); // Filter to requester's restaurant

            List<Branch> branches = branchRepository.findByRestaurantId(restaurantId);
            return branches.stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
        } else if ("ROLE_ADMIN".equals(requesterRole)) {
            // ADMIN can see their own branch (read-only)
            // Get requester to find their branch
            String requesterEmail = org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getName();
            User requester = userRepository.findAll().stream()
                    .filter(u -> requesterEmail.equals(u.getEmail()))
                    .findFirst()
                    .orElse(null);

            if (requester == null || requester.getBranchId() == null) {
                throw new BadRequestException("Requester branch not found");
            }

            // ADMIN can only see their own branch
            Branch branch = branchRepository.findById(requester.getBranchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
            return List.of(toDTO(branch));
        } else {
            throw new BadRequestException("Not allowed to list branches");
        }
    }

    @Override
    public BranchDTO updateBranch(Long branchId, UpdateBranchRequest request, String requesterRole,
            Long requesterRestaurantId) {
        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can update branches");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        // MULTI-TENANT VALIDATION: Superadmin can only update branches from their
        // restaurant
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
        }

        Restaurant restaurant = restaurantRepository.findById(branch.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            throw new BadRequestException("Cannot update branch from different restaurant");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            branch.setName(request.getName());
        }

        branch = branchRepository.save(branch);
        return toDTO(branch);
    }

    @Override
    public void deleteBranch(Long branchId, String requesterRole, Long requesterRestaurantId) {
        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can delete branches");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        // MULTI-TENANT VALIDATION: Superadmin can only delete branches from their
        // restaurant
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
        }

        Restaurant restaurant = restaurantRepository.findById(branch.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            throw new BadRequestException("Cannot delete branch from different restaurant");
        }

        branchRepository.deleteById(branchId);
    }

    @Override
    public BranchDTO assignAdmin(Long branchId, Long adminUserId, String requesterRole, Long requesterRestaurantId) {
        logger.info("Assigning admin userId={} to branchId={}, requesterRole={}, requesterRestaurantId={}",
                adminUserId, branchId, requesterRole, requesterRestaurantId);

        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can assign admins to branches");
        }

        if (branchId == null) {
            throw new BadRequestException("Branch ID cannot be null");
        }

        if (adminUserId == null) {
            throw new BadRequestException("Admin User ID cannot be null");
        }

        // Find branch by ID - use strict branchId from path
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> {
                    logger.warn("Branch not found with ID: {}", branchId);
                    return new ResourceNotFoundException("Branch not found with ID: " + branchId);
                });

        logger.debug("Found branch: id={}, name={}, restaurantId={}, adminUserId={}",
                branch.getId(), branch.getName(), branch.getRestaurantId(), branch.getAdminUserId());

        // RULE 2: One branch can have only one admin
        // Check if branch already has an admin assigned
        if (branch.getAdminUserId() != null && !branch.getAdminUserId().equals(adminUserId)) {
            logger.warn("Branch {} already has an admin assigned: adminUserId={}. Cannot assign new admin: {}",
                    branchId, branch.getAdminUserId(), adminUserId);
            throw new BadRequestException(
                    "This branch already has an assigned admin. Please remove the existing admin before assigning a new one.");
        }

        // MULTI-TENANT VALIDATION: Verify branch belongs to requester's restaurant
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
        }

        Restaurant restaurant = restaurantRepository.findById(branch.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            logger.warn(
                    "Branch restaurant ownership mismatch: branch.restaurantId={}, ownerUserId={}, currentUserId={}",
                    branch.getRestaurantId(), restaurant.getOwnerUserId(), currentUserId);
            throw new BadRequestException(
                    String.format("Cannot assign admin to branch from different restaurant. Branch restaurantId: %d",
                            branch.getRestaurantId()));
        }

        // Find admin user by ID - search through all users
        List<User> allUsers = userRepository.findAll();
        logger.debug("Searching for admin userId={} among {} total users", adminUserId, allUsers.size());

        User admin = null;

        // First, try to find by exact ID match
        for (User u : allUsers) {
            if (adminUserId.equals(u.getId()) && "ROLE_ADMIN".equals(u.getRole())) {
                admin = u;
                logger.debug("Found admin user: email={}, id={}, role={}, restaurantId={}, branchId={}",
                        u.getEmail(), u.getId(), u.getRole(), u.getRestaurantId(), u.getBranchId());
                break;
            }
        }

        // If not found, provide detailed error message
        if (admin == null) {
            long adminCount = allUsers.stream()
                    .filter(u -> "ROLE_ADMIN".equals(u.getRole()))
                    .count();
            long usersWithMatchingId = allUsers.stream()
                    .filter(u -> adminUserId.equals(u.getId()))
                    .count();

            logger.warn("Admin user not found: adminUserId={}, totalAdmins={}, usersWithMatchingId={}",
                    adminUserId, adminCount, usersWithMatchingId);

            throw new ResourceNotFoundException(
                    String.format(
                            "Admin user not found with ID: %d. Found %d total admin users, %d users with matching ID. "
                                    +
                                    "Please verify the admin user exists and has ROLE_ADMIN role. " +
                                    "Note: If this user was created before the ID fix, their ID may be null. " +
                                    "Consider updating the user or using a different admin user.",
                            adminUserId, adminCount, usersWithMatchingId));
        }

        // RULE 1 & 3: One admin can belong to only one branch at a time
        // Find old branch where admin is currently assigned (if any)
        Long oldBranchId = admin.getBranchId();
        if (oldBranchId != null && !oldBranchId.equals(branchId)) {
            logger.info("Removing admin {} from previous branch {}", adminUserId, oldBranchId);

            // Find the old branch
            List<Branch> oldBranches = branchRepository.findByAdminUserId(adminUserId);
            for (Branch oldBranch : oldBranches) {
                if (oldBranch.getId().equals(oldBranchId)) {
                    // Clear old branch's admin assignment
                    oldBranch.setAdminUserId(null);
                    branchRepository.save(oldBranch);
                    logger.info("Cleared admin assignment from old branch: branchId={}, oldAdminUserId={}",
                            oldBranchId, adminUserId);
                    break;
                }
            }

            // Also check if admin is assigned to any other branches (cleanup orphaned
            // references)
            for (Branch oldBranch : oldBranches) {
                if (!oldBranch.getId().equals(branchId) && adminUserId.equals(oldBranch.getAdminUserId())) {
                    oldBranch.setAdminUserId(null);
                    branchRepository.save(oldBranch);
                    logger.warn("Cleaned up orphaned admin reference: branchId={}, adminUserId={}",
                            oldBranch.getId(), adminUserId);
                }
            }
        }

        // Assign admin to new branch
        logger.info("Assigning admin userId={} to branchId={}", adminUserId, branchId);
        branch.setAdminUserId(adminUserId);
        branch = branchRepository.save(branch);
        logger.info("Saved updated branch: branchId={}, adminUserId={}", branchId, adminUserId);

        // RULE 4: Ensure both sides are consistent
        // Update admin's branchId and restaurantId to match the branch
        admin.setBranchId(branchId);
        if (branch.getRestaurantId() != null) {
            // Update admin's restaurantId to match branch (allows superadmin to reassign
            // admins)
            if (admin.getRestaurantId() == null || !admin.getRestaurantId().equals(branch.getRestaurantId())) {
                logger.info("Updating admin restaurantId from {} to {} to match branch",
                        admin.getRestaurantId(), branch.getRestaurantId());
                admin.setRestaurantId(branch.getRestaurantId());
            }
        }
        userRepository.save(admin);
        logger.info("Saved updated admin user: email={}, branchId={}, restaurantId={}",
                admin.getEmail(), admin.getBranchId(), admin.getRestaurantId());
        logger.info("Admin-branch assignment completed successfully: adminId={}, branchId={}",
                adminUserId, branchId);

        return toDTO(branch);
    }

    @Override
    public BranchDTO unassignAdmin(Long branchId, String requesterRole, Long requesterRestaurantId) {
        logger.info("Unassigning admin from branchId={}, requesterRole={}, requesterRestaurantId={}",
                branchId, requesterRole, requesterRestaurantId);

        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can unassign admins from branches");
        }

        if (branchId == null) {
            throw new BadRequestException("Branch ID cannot be null");
        }

        // Find branch by ID
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> {
                    logger.warn("Branch not found with ID: {}", branchId);
                    return new ResourceNotFoundException("Branch not found with ID: " + branchId);
                });

        logger.debug("Found branch: id={}, name={}, restaurantId={}, adminUserId={}",
                branch.getId(), branch.getName(), branch.getRestaurantId(), branch.getAdminUserId());

        // Check if branch has an admin assigned
        Long adminUserId = branch.getAdminUserId();
        if (adminUserId == null) {
            logger.info("Branch {} does not have an admin assigned. Nothing to unassign.", branchId);
            return toDTO(branch); // Return branch as-is (idempotent)
        }

        // MULTI-TENANT VALIDATION: Verify branch belongs to requester's restaurant
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new com.Plateful.Plateful.exception.UnauthorizedException("User ID not found in request context");
        }

        Restaurant restaurant = restaurantRepository.findById(branch.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            logger.warn(
                    "Branch restaurant ownership mismatch: branch.restaurantId={}, ownerUserId={}, currentUserId={}",
                    branch.getRestaurantId(), restaurant.getOwnerUserId(), currentUserId);
            throw new BadRequestException(
                    String.format("Cannot unassign admin from branch in different restaurant. Branch restaurantId: %d",
                            branch.getRestaurantId()));
        }

        // Find the admin user
        User admin = userRepository.findAll().stream()
                .filter(u -> adminUserId.equals(u.getId()))
                .findFirst()
                .orElse(null);

        if (admin == null) {
            logger.warn("Admin user with ID {} not found. Proceeding to unassign from branch only.", adminUserId);
        } else {
            // Clear admin's branchId
            logger.info("Clearing branchId from admin userId={} (email: {})", adminUserId, admin.getEmail());
            admin.setBranchId(null);
            userRepository.save(admin);
            logger.info("Cleared admin's branchId. Admin user: email={}, branchId={}", admin.getEmail(),
                    admin.getBranchId());
        }

        // Remove admin from branch
        logger.info("Removing admin userId={} from branchId={}", adminUserId, branchId);
        branch.setAdminUserId(null);
        branch = branchRepository.save(branch);
        logger.info("Saved updated branch: branchId={}, adminUserId=null", branchId);
        logger.info("Admin-branch unassignment completed successfully: adminId={}, branchId={}",
                adminUserId, branchId);

        return toDTO(branch);
    }

    private BranchDTO toDTO(Branch branch) {
        return new BranchDTO(branch.getId(), branch.getName(), branch.getRestaurantId(), branch.getAdminUserId());
    }
}
