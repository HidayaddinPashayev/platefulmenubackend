package com.Plateful.Plateful.modules.kitchen.domain.port;

import com.Plateful.Plateful.entity.KitchenPin;

import java.util.Optional;

/**
 * Port interface for Kitchen PIN repository operations.
 * Follows Hexagonal Architecture pattern.
 */
public interface KitchenPinRepositoryPort {
    /**
     * Find Kitchen PIN by branch ID.
     */
    Optional<KitchenPin> findByBranchId(Long branchId);

    /**
     * Save or update Kitchen PIN.
     */
    KitchenPin save(KitchenPin pin);

    /**
     * Delete Kitchen PIN for a branch (optional, for cleanup).
     */
    void deleteByBranchId(Long branchId);
}

