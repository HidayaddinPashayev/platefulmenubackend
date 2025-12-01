package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Optional<Order> findById(Long id);

    Optional<Order> findByIdAndGuestSessionId(Long id, String guestSessionId);

    List<Order> findByRestaurantId(Long restaurantId);

    List<Order> findByGuestSessionId(String guestSessionId);

    List<Order> findByBranchId(Long branchId);

    Order save(Order order);

    Order saveWithItems(Order order, java.util.List<com.Plateful.Plateful.entity.OrderItem> items);

    long count();
}
