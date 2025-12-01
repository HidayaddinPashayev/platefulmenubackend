package com.Plateful.Plateful.modules.kitchen.domain.port;

import com.Plateful.Plateful.entity.KitchenSession;

import java.util.Optional;

/**
 * Port interface for Kitchen Device Session (KDS) repository operations.
 * Follows Hexagonal Architecture pattern.
 */
public interface KitchenSessionRepositoryPort {
    /**
     * Save or update Kitchen Session.
     */
    KitchenSession save(KitchenSession session);

    /**
     * Find Kitchen Session by token.
     */
    Optional<KitchenSession> findByToken(String token);

    /**
     * Deactivate a session (set active=false).
     */
    void deactivate(KitchenSession session);

    /**
     * Delete expired sessions (optional, for cleanup).
     */
    void deleteExpiredSessions();
}

