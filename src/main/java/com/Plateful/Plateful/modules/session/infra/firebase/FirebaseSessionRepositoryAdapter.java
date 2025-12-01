package com.Plateful.Plateful.modules.session.infra.firebase;

import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.modules.session.domain.SessionSummary;
import com.Plateful.Plateful.modules.session.domain.port.SessionRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class FirebaseSessionRepositoryAdapter extends AbstractFirebaseRepository implements SessionRepositoryPort {

    @Autowired
    public FirebaseSessionRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<DiningSession> findById(String sessionId) {
        if (sessionId == null) {
            return Optional.empty();
        }
        return getOnce(db().child("sessions").child(sessionId), DiningSession.class);
    }

    @Override
    public Optional<DiningSession> findActiveByTableId(Long tableId) {
        if (tableId == null) {
            return Optional.empty();
        }
        Optional<String> sessionId = getOnce(db().child("tableSessionsIndex").child(String.valueOf(tableId)),
                String.class);
        if (sessionId.isEmpty() || sessionId.get() == null || sessionId.get().isBlank()) {
            return Optional.empty();
        }
        Optional<DiningSession> session = findById(sessionId.get());
        if (session.isPresent() && session.get().isActive()) {
            return session;
        }
        // Clear stale mapping when session is missing or inactive
        clearActiveSessionForTable(tableId);
        return Optional.empty();
    }

    @Override
    public void save(DiningSession session) {
        if (session == null || session.getId() == null) {
            return;
        }
        setValue("sessions/" + session.getId(), session);
    }

    @Override
    public void saveClosedSummary(SessionSummary summary) {
        if (summary == null || summary.getSessionId() == null) {
            return;
        }
        setValue("closed_sessions/" + summary.getSessionId(), summary);
    }

    @Override
    public List<DiningSession> findActiveSessions() {
        return getList(db().child("sessions"), DiningSession.class).stream()
                .filter(session -> session != null && session.isActive())
                .collect(Collectors.toList());
    }

    @Override
    public List<DiningSession> findActiveSessionsByBranch(Long branchId) {
        if (branchId == null) {
            return List.of();
        }
        return findActiveSessions().stream()
                .filter(session -> session.getBranchId() != null && branchId.equals(session.getBranchId()))
                .collect(Collectors.toList());
    }

    @Override
    public void setActiveSessionForTable(Long tableId, String sessionId) {
        if (tableId == null) {
            return;
        }
        if (sessionId == null || sessionId.isBlank()) {
            clearActiveSessionForTable(tableId);
            return;
        }
        setValue("tableSessionsIndex/" + tableId, sessionId);
    }

    @Override
    public void clearActiveSessionForTable(Long tableId) {
        if (tableId == null) {
            return;
        }
        db().child("tableSessionsIndex").child(String.valueOf(tableId)).removeValueAsync();
    }
}
