package com.Plateful.Plateful.modules.waiter.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;

import java.util.List;

public interface WaiterApplicationService {
    List<OrderResponseDTO> getOrders(Long branchId);

    OrderResponseDTO serveOrder(Long orderId);
}

