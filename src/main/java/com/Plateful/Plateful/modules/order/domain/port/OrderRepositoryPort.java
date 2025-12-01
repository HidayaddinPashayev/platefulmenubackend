package com.Plateful.Plateful.modules.order.domain.port;

import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;

import java.util.List;
import java.util.Optional;

public interface OrderRepositoryPort {
    Optional<Order> findById(Long id);

    Optional<Order> findByIdAndBranchId(Long id, Long branchId);

    Optional<Order> findByIdAndGuestSessionId(Long id, String guestSessionId);

    List<Order> findByRestaurantId(Long restaurantId);

    List<Order> findByGuestSessionId(String guestSessionId);

    List<Order> findByBranchId(Long branchId);

    List<Order> findBySessionId(String sessionId);

    List<Order> findByBranchIdAndStatus(Long branchId, String status);

    List<Order> findByStatus(String status);

    Order save(Order order);

    Order saveWithItems(Order order, List<OrderItem> items);

    long count();
}
