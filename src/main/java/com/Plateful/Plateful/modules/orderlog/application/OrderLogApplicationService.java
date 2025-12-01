package com.Plateful.Plateful.modules.orderlog.application;

import com.Plateful.Plateful.modules.order.domain.OrderStatus;

public interface OrderLogApplicationService {

    void logStatusChange(Long orderId,
                         OrderStatus previousStatus,
                         OrderStatus newStatus,
                         String changedBy,
                         String notes);
}

