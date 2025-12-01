package com.Plateful.Plateful.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for creating a new order
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDTO {

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    private String guestSessionId; // UUID for anonymous customers

    /**
     * Identifies the customer who owns the order.
     * For authenticated customers this can be the user ID (stringified),
     * otherwise a generated guest/customer identifier from the client.
     */
    private String customerId;

    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderItemDTO> items;
}

