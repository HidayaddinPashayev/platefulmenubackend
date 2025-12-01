package com.Plateful.Plateful.modules.menu.domain.port;

import com.Plateful.Plateful.entity.MenuItem;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepositoryPort {
    Optional<MenuItem> findById(Long id);

    List<MenuItem> findByRestaurantId(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsAvailable(Long restaurantId, boolean isAvailable);

    MenuItem save(MenuItem menuItem);
}
