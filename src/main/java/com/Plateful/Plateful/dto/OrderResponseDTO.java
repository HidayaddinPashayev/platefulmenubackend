package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * DTO for order response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {

    private Long id;
    private Long restaurantId;
    private Long tableId;
    private String tableName;
    private Long branchId;
    private String guestSessionId;
    private String createdBy;
    private String status;
    private Long totalCents;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
    private List<OrderItemDTO> items;
    private String notes; // Optional notes/special instructions for the order
}
