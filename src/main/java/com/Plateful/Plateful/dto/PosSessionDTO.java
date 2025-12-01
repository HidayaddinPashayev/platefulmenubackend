package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Snapshot of an active POS dining session used by the Superadmin dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosSessionDTO {
    private String sessionId;
    private Long restaurantId;
    private Long branchId;
    private Long tableId;
    private String sessionOwnerId;
    private boolean active;
    private Instant openedAt;
}
