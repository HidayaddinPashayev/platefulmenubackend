package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * OrderLog model stored in Firebase.
 * Audit trail for order status changes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLog {

    private Long id;
    private Long orderId;
    private String changedBy; // user identifier (can be user id, username, or guest session)
    private String previousStatus;
    private String newStatus;
    private Instant timestamp;
    private String notes; // Optional notes about the change
}
