package com.Plateful.Plateful.modules.kitchen.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;

import java.util.List;

public interface KitchenApplicationService {

    /**
     * @deprecated Use {@link #acceptOrder(Long, Long)} to enforce branch-level access.
     */
    @Deprecated
    OrderResponseDTO acceptOrder(Long orderId);

    /**
     * @deprecated Use {@link #markOrderReady(Long, Long)} to enforce branch-level access.
     */
    @Deprecated
    OrderResponseDTO markOrderPrepared(Long orderId);

    /**
     * @deprecated Use {@link #getOrdersByBranch(Long)} to enforce branch-level access.
     */
    @Deprecated
    List<OrderResponseDTO> getActiveOrders();

    /**
     * Get all active orders for a specific branch (ORDERED, PREPARING, PREPARED_WAITING).
     */
    List<OrderResponseDTO> getOrdersByBranch(Long branchId);

    /**
     * Accept an order for the provided branch (ORDERED -> PREPARING).
     */
    OrderResponseDTO acceptOrder(Long branchId, Long orderId);

    /**
     * Mark an order as ready for the provided branch (PREPARING -> PREPARED_WAITING).
     */
    OrderResponseDTO markOrderReady(Long branchId, Long orderId);
}
