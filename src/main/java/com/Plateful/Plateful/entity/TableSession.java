package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * TableSession model stored in Firebase.
 * Represents an active session at a table, created when QR is scanned for the
 * first time.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableSession {

    private String id; // UUID
    private Long branchId;
    private Long tableId;
    private Long restaurantId;
    private String sessionOwnerId;
    private Boolean active = true;
    private Instant startedAt;
    private Instant closedAt;
}
