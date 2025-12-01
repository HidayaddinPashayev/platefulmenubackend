package com.Plateful.Plateful.modules.restaurant.application;

import com.Plateful.Plateful.dto.RestaurantDTO;
import com.Plateful.Plateful.dto.CreateRestaurantRequest;
import com.Plateful.Plateful.dto.UpdateRestaurantRequest;

import java.util.List;

public interface RestaurantApplicationService {
    RestaurantDTO createRestaurant(CreateRestaurantRequest request, String requesterRole, Long requesterRestaurantId);
    
    RestaurantDTO getRestaurant(Long restaurantId, String requesterRole, Long requesterRestaurantId);
    
    List<RestaurantDTO> listRestaurants(String requesterRole, Long requesterRestaurantId);
    
    RestaurantDTO updateRestaurant(Long restaurantId, UpdateRestaurantRequest request, String requesterRole, Long requesterRestaurantId);
    
    void deleteRestaurant(Long restaurantId, String requesterRole, Long requesterRestaurantId);
}

