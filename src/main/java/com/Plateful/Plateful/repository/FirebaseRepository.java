package com.Plateful.Plateful.repository;

import com.Plateful.Plateful.entity.*;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction over Firebase Realtime Database for CRUD operations.
 * Mirrors the methods used by existing services so controllers remain unchanged.
 */
public interface FirebaseRepository {

    // Users
    Optional<User> findUserByUsername(String username);
    boolean userExistsByUsername(String username);
    User saveUser(User user);

    // Restaurants
    Optional<Restaurant> findRestaurantById(Long id);
    Restaurant saveRestaurant(Restaurant restaurant);

    // Tables
    Optional<TableEntity> findTableById(Long id);
    List<TableEntity> findTablesByRestaurantId(Long restaurantId);
    TableEntity saveTable(TableEntity table);

    // Menu Items
    Optional<MenuItem> findMenuItemById(Long id);
    List<MenuItem> findMenuItemsByRestaurantId(Long restaurantId);
    List<MenuItem> findMenuItemsByRestaurantIdAndIsAvailable(Long restaurantId, boolean isAvailable);
    MenuItem saveMenuItem(MenuItem menuItem);

    // Orders
    Optional<Order> findOrderById(Long id);
    Optional<Order> findOrderByIdAndGuestSessionId(Long id, String guestSessionId);
    List<Order> findOrdersByRestaurantId(Long restaurantId);
    List<Order> findOrdersByGuestSessionId(String guestSessionId);
    List<Order> findOrdersByBranchId(Long branchId);
    Order saveOrderWithItems(Order order, List<OrderItem> items);
    Order saveOrder(Order order);
    long countOrders();
}


