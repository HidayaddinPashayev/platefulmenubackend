package com.Plateful.Plateful.modules.order.application;

import com.Plateful.Plateful.dto.OrderLogResponseDTO;

import java.util.List;

public interface OrderLogApplicationService {
    List<OrderLogResponseDTO> getOrderLogs(Long orderId);
}

