package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.TableEntity;

import java.util.List;
import java.util.Optional;

public interface TableRepository {
    Optional<TableEntity> findById(Long id);

    List<TableEntity> findByRestaurantId(Long restaurantId);

    TableEntity save(TableEntity table);
}
