package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.OrderItem;

import java.util.List;

public interface OrderItemRepository {
    List<OrderItem> findByOrderId(Long orderId);
}
