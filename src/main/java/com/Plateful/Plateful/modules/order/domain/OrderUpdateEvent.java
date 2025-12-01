package com.Plateful.Plateful.modules.order.domain;

import com.Plateful.Plateful.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderUpdateEvent {
    private Order order;
    private Long orderId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private Long restaurantId;
    private Long branchId;
    private Long tableId;
    private String guestSessionId;
    private String changedBy;
    private String changedByRole;
    private Instant timestamp;
}
