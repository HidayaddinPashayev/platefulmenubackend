package com.Plateful.Plateful.modules.qr.domain.port;

import com.Plateful.Plateful.entity.Restaurant;

import java.util.Optional;

public interface RestaurantReadPort {
    Optional<Restaurant> findById(Long id);
}
