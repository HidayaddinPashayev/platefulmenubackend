package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Encapsulates the public session state that is exposed to guests scanning the
 * table QR code.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableSessionStatusResponse {
    private boolean active;
    private String sessionId;
    private Long tableId;
    private Long branchId;
    private String sessionOwnerId;
    private Instant startedAt;

    public static TableSessionStatusResponse active(SessionResponseDTO session) {
        if (session == null) {
            return inactive(null);
        }
        return new TableSessionStatusResponse(
                Boolean.TRUE.equals(session.getActive()),
                session.getId(),
                session.getTableId(),
                session.getBranchId(),
                session.getSessionOwnerId(),
                session.getStartedAt());
    }

    public static TableSessionStatusResponse inactive(Long tableId) {
        return new TableSessionStatusResponse(false, null, tableId, null, null, null);
    }
}
