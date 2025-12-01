package com.Plateful.Plateful.modules.waiter.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;

import java.util.List;

public interface WaiterOrderApplicationService {

    List<OrderResponseDTO> listBranchOrders();

    OrderResponseDTO serveOrder(Long orderId);
}

