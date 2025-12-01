package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Kitchen Device Session (KDS) model stored in Firebase.
 * Represents an active session for a kitchen device authenticated via PIN.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenSession {

    private String id; // Internal ID (UUID or Long as string)
    private Long branchId; // Branch this session belongs to
    private String token; // Secure random token (UUID or 256-bit)
    private Instant createdAt;
    private Instant expiresAt; // Session expiry (e.g., now + 12 hours)
    private Boolean active = true; // For potential manual revoke
}

