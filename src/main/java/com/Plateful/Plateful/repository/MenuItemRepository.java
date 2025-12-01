package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.MenuItem;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository {
    Optional<MenuItem> findById(Long id);

    List<MenuItem> findByRestaurantId(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsAvailable(Long restaurantId, boolean isAvailable);

    MenuItem save(MenuItem menuItem);
}
