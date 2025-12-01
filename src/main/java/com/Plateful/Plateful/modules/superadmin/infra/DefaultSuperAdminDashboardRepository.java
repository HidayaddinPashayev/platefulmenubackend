package com.Plateful.Plateful.modules.superadmin.infra;

import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.session.domain.port.SessionRepositoryPort;
import com.Plateful.Plateful.modules.superadmin.domain.port.SuperAdminDashboardRepository;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.OrderItemRepository;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DefaultSuperAdminDashboardRepository implements SuperAdminDashboardRepository {

    private final BranchRepositoryPort branchRepository;
    private final UserRepositoryPort userRepository;
    private final OrderRepositoryPort orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepositoryPort menuItemRepository;
    private final SessionRepositoryPort sessionRepository;
    private final TableRepositoryPort tableRepository;

    public DefaultSuperAdminDashboardRepository(BranchRepositoryPort branchRepository,
                                                UserRepositoryPort userRepository,
                                                OrderRepositoryPort orderRepository,
                                                OrderItemRepository orderItemRepository,
                                                RestaurantRepository restaurantRepository,
                                                MenuItemRepositoryPort menuItemRepository,
                                                SessionRepositoryPort sessionRepository,
                                                TableRepositoryPort tableRepository) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
        this.sessionRepository = sessionRepository;
        this.tableRepository = tableRepository;
    }

    @Override
    public List<Branch> findAllBranches() {
        return branchRepository.findAll();
    }

    @Override
    public Optional<Branch> findBranchById(Long branchId) {
        return branchRepository.findById(branchId);
    }

    @Override
    public Branch saveBranch(Branch branch) {
        return branchRepository.save(branch);
    }

    @Override
    public void deleteBranch(Long branchId) {
        branchRepository.deleteById(branchId);
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        // Multi-tenant: Legacy method - maps username to email lookup for backward compatibility
        // Note: username should actually be email in multi-tenant architecture
        String normalizedEmail = username != null ? username.trim().toLowerCase() : null;
        return normalizedEmail != null ? userRepository.findByEmail(normalizedEmail) : Optional.empty();
    }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(String username) {
        // Multi-tenant: Legacy method - maps username to email for backward compatibility
        // Note: username should actually be email in multi-tenant architecture
        String normalizedEmail = username != null ? username.trim().toLowerCase() : null;
        if (normalizedEmail != null) {
            userRepository.deleteByEmail(normalizedEmail);
        }
    }

    @Override
    public List<Order> findOrdersByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    @Override
    public List<Order> findOrdersByBranch(Long branchId) {
        return orderRepository.findByBranchId(branchId);
    }

    @Override
    public List<Order> findOrdersBySession(String sessionId) {
        return orderRepository.findByGuestSessionId(sessionId);
    }

    @Override
    public List<OrderItem> findOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    public Optional<Restaurant> findRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId);
    }

    @Override
    public List<MenuItem> findMenuItems(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    @Override
    public List<DiningSession> findActiveSessions() {
        return sessionRepository.findActiveSessions();
    }

    @Override
    public Optional<TableEntity> findTableById(Long tableId) {
        return tableRepository.findById(tableId);
    }
}
