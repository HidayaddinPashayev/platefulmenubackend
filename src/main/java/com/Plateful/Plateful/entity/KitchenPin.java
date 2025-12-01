package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Kitchen PIN model stored in Firebase.
 * Each branch has one Kitchen PIN (6-digit numeric).
 * PIN is stored as a BCrypt hash, never in plain text.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenPin {

    private Long branchId; // Primary key / identifier
    private String hashedPin; // BCrypt hash of the 6-digit PIN
    private Instant createdAt;
    private Instant updatedAt;
}

