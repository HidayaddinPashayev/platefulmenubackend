package com.Plateful.Plateful.modules.order.domain.port;

import com.Plateful.Plateful.entity.OrderLog;

import java.util.List;

public interface OrderLogRepositoryPort {
    List<OrderLog> findByOrderId(Long orderId);

    OrderLog save(OrderLog orderLog);

    long count();
}

