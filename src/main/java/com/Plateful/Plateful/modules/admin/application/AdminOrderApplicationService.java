package com.Plateful.Plateful.modules.admin.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;

import java.util.List;

public interface AdminOrderApplicationService {

    List<OrderResponseDTO> listRestaurantOrders();

    OrderResponseDTO completeOrder(Long orderId);
}

