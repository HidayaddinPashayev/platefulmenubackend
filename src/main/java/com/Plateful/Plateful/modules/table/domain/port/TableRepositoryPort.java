package com.Plateful.Plateful.modules.table.domain.port;

import com.Plateful.Plateful.entity.TableEntity;

import java.util.List;
import java.util.Optional;

public interface TableRepositoryPort {
    Optional<TableEntity> findById(Long id);

    List<TableEntity> findByRestaurantId(Long restaurantId);

    List<TableEntity> findByBranchId(Long branchId);

    TableEntity save(TableEntity table);
}
