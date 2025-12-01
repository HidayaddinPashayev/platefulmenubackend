package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {
    Optional<Restaurant> findById(Long id);

    Optional<Restaurant> findByOwnerUserId(Long ownerUserId);

    Restaurant save(Restaurant restaurant);
    
    void deleteById(Long id);
}
