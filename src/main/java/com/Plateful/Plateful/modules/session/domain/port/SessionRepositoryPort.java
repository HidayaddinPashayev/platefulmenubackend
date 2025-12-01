package com.Plateful.Plateful.modules.session.domain.port;

import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.modules.session.domain.SessionSummary;

import java.util.List;
import java.util.Optional;

public interface SessionRepositoryPort {

    Optional<DiningSession> findById(String sessionId);

    Optional<DiningSession> findActiveByTableId(Long tableId);

    void save(DiningSession session);

    void saveClosedSummary(SessionSummary summary);

    /**
     * Returns all active sessions across the platform.
     */
    List<DiningSession> findActiveSessions();

    /**
     * Returns active sessions filtered by branch when the repository supports it.
     */
    List<DiningSession> findActiveSessionsByBranch(Long branchId);

    void setActiveSessionForTable(Long tableId, String sessionId);

    void clearActiveSessionForTable(Long tableId);
}
