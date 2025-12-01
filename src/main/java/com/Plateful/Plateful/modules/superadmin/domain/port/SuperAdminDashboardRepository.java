package com.Plateful.Plateful.modules.superadmin.domain.port;

import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.entity.User;

import java.util.List;
import java.util.Optional;

public interface SuperAdminDashboardRepository {

    List<Branch> findAllBranches();

    Optional<Branch> findBranchById(Long branchId);

    Branch saveBranch(Branch branch);

    void deleteBranch(Long branchId);

    List<User> findAllUsers();

    Optional<User> findUserByUsername(String username);

    User saveUser(User user);

    void deleteUser(String username);

    List<Order> findOrdersByRestaurant(Long restaurantId);

    List<Order> findOrdersByBranch(Long branchId);

    List<Order> findOrdersBySession(String sessionId);

    List<OrderItem> findOrderItems(Long orderId);

    Optional<Restaurant> findRestaurant(Long restaurantId);

    List<MenuItem> findMenuItems(Long restaurantId);

    List<DiningSession> findActiveSessions();

    Optional<TableEntity> findTableById(Long tableId);
}
