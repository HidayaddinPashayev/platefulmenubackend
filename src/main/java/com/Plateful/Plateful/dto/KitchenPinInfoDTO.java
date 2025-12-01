package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for Kitchen PIN information (non-sensitive).
 * Used for admin/superadmin PIN management endpoints.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenPinInfoDTO {
    private Long branchId;
    private Boolean isSet; // Whether a PIN is configured for this branch
    private Instant createdAt; // When PIN was first created
    private Instant lastUpdatedAt; // When PIN was last updated
    private String maskedPin; // e.g., "••••56" - last 2 digits visible
    private String pin; // Full PIN - ONLY returned when generating a new PIN (once)
}

