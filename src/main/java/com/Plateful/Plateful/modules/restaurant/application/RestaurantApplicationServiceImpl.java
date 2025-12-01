package com.Plateful.Plateful.modules.restaurant.application;

import com.Plateful.Plateful.dto.RestaurantDTO;
import com.Plateful.Plateful.dto.CreateRestaurantRequest;
import com.Plateful.Plateful.dto.UpdateRestaurantRequest;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    private boolean isSuperAdmin(String role) {
        return "ROLE_SUPERADMIN".equals(role);
    }

    @Override
    public RestaurantDTO createRestaurant(CreateRestaurantRequest request, String requesterRole,
            Long requesterRestaurantId) {
        // MULTI-TENANT: Restaurants can only be created by Plateful internal admin
        // Superadmins cannot create restaurants - they are created with superadmins via
        // Plateful admin
        throw new BadRequestException("Restaurants can only be created by Plateful internal admin. " +
                "Use /api/plateful-admin/restaurants to create restaurants with superadmins.");
    }

    @Override
    public RestaurantDTO getRestaurant(Long restaurantId, String requesterRole, Long requesterRestaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // MULTI-TENANT VALIDATION: Tenant isolation
        // Superadmin can only see their own restaurant
        if (isSuperAdmin(requesterRole)) {
            Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
            if (currentUserId == null) {
                throw new UnauthorizedException("User ID not found in request context");
            }
            // MULTI-TENANT RULE: Verify superadmin owns this restaurant (1-to-1
            // relationship)
            if (!restaurant.getOwnerUserId().equals(currentUserId)) {
                throw new ResourceNotFoundException("Restaurant not found");
            }
        } else {
            // ADMIN cannot access restaurant details directly
            throw new BadRequestException("Only SUPERADMIN can view restaurant details");
        }

        return toDTO(restaurant);
    }

    @Override
    public List<RestaurantDTO> listRestaurants(String requesterRole, Long requesterRestaurantId) {
        // MULTI-TENANT: Superadmin can only see their own restaurant
        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can list restaurants");
        }

        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new UnauthorizedException("User ID not found in request context");
        }

        // MULTI-TENANT: Superadmin sees only their restaurant (1-to-1 relationship)
        // Find restaurant by ownerUserId instead of by restaurantId
        Restaurant restaurant = restaurantRepository.findByOwnerUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        return List.of(toDTO(restaurant));
    }

    @Override
    public RestaurantDTO updateRestaurant(Long restaurantId, UpdateRestaurantRequest request, String requesterRole,
            Long requesterRestaurantId) {
        if (!isSuperAdmin(requesterRole)) {
            throw new BadRequestException("Only SUPERADMIN can update restaurants");
        }

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        // MULTI-TENANT VALIDATION: Superadmin can only update their own restaurant
        Long currentUserId = com.Plateful.Plateful.util.RequestContext.getUserId();
        if (currentUserId == null) {
            throw new UnauthorizedException("User ID not found in request context");
        }

        // MULTI-TENANT RULE: Verify superadmin owns this restaurant (1-to-1
        // relationship)
        if (!restaurant.getOwnerUserId().equals(currentUserId)) {
            throw new BadRequestException("Cannot update restaurant - ownership verification failed");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            restaurant.setName(request.getName());
        }
        if (request.getTimezone() != null) {
            restaurant.setTimezone(request.getTimezone());
        }
        if (request.getCurrency() != null) {
            restaurant.setCurrency(request.getCurrency());
        }
        if (request.getSettingsJson() != null) {
            restaurant.setSettingsJson(request.getSettingsJson());
        }

        restaurant = restaurantRepository.save(restaurant);
        return toDTO(restaurant);
    }

    @Override
    public void deleteRestaurant(Long restaurantId, String requesterRole, Long requesterRestaurantId) {
        // MULTI-TENANT: Restaurants can only be deleted by Plateful internal admin
        // Superadmins cannot delete restaurants
        throw new BadRequestException("Restaurants can only be deleted by Plateful internal admin. " +
                "Contact Plateful support to delete a restaurant.");
    }

    private RestaurantDTO toDTO(Restaurant restaurant) {
        return new RestaurantDTO(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getOwnerUserId(),
                restaurant.getTimezone(),
                restaurant.getCurrency(),
                restaurant.getSettingsJson());
    }
}
