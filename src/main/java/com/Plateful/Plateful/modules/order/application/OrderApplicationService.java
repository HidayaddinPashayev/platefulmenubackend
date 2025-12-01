package com.Plateful.Plateful.modules.order.application;

import com.Plateful.Plateful.dto.OrderRequestDTO;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.dto.UpdateOrderStatusRequest;

import java.util.List;

public interface OrderApplicationService {
    OrderResponseDTO createOrder(OrderRequestDTO orderRequest);

    OrderResponseDTO getOrderById(Long orderId, String guestSessionId);

    OrderResponseDTO updateOrderStatus(Long orderId, String status);

    OrderResponseDTO updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);

    OrderResponseDTO updateOrder(Long orderId, OrderRequestDTO updateRequest);

    OrderResponseDTO cancelOrder(Long orderId, String customerId, String guestSessionId);

    List<OrderResponseDTO> getOrdersBySessionId(String sessionId);

    List<OrderResponseDTO> getOrdersByBranchIdAndStatus(Long branchId, String status);
}
