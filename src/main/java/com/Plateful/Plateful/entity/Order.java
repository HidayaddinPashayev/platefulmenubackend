package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Order model stored in Firebase.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private Long id;
    private Long restaurantId;
    private Long branchId; // Branch ID where the order was placed
    private Long tableId;
    private String guestSessionId; // UUID for anonymous customers
    private String status = "ORDERED"; // ORDERED, PREPARING, PREPARED_WAITING, SERVED, COMPLETED, CANCELLED
    private String createdBy; // Could be authenticated user id or guest session
    private Long totalCents = 0L;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version = 0L;
    private List<OrderItem> orderItems = new ArrayList<>();
}
