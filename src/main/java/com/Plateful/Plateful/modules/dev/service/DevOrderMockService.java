package com.Plateful.Plateful.modules.dev.service;

import com.Plateful.Plateful.dto.OrderItemDTO;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.entity.*;
import com.Plateful.Plateful.modules.dev.dto.DevOrderMockResponse;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Dev Mode Order Mock Service
 * Creates mock orders for testing with specific statuses and scenarios
 * 
 * DEV-ONLY: This service is completely disabled in production
 * via @Profile("dev")
 */
@Service
@Profile("dev")
@RequiredArgsConstructor
public class DevOrderMockService {

    private static final Logger logger = LoggerFactory.getLogger(DevOrderMockService.class);
    private static final Random random = new Random();

    private final OrderRepositoryPort orderRepository;
    private final MenuItemRepositoryPort menuItemRepository;
    private final TableRepositoryPort tableRepository;

    // Default IDs for demo data
    private static final Long DEFAULT_RESTAURANT_ID = 1L;
    private static final Long DEFAULT_BRANCH_ID = 1L;

    /**
     * Create a mock order with specified status
     * 
     * @param status  Order status (ORDERED, PREPARING, PREPARED_WAITING, SERVED,
     *                COMPLETED)
     * @param tableId Optional table ID (defaults to 1)
     * @return Mock order response
     */
    public DevOrderMockResponse createMockOrder(String status, Long tableId) {
        logger.info("Dev Mode: Creating mock order with status={}, tableId={}", status, tableId);

        // Normalize status
        if (status != null && !status.startsWith("ROLE_")) {
            status = status.toUpperCase();
        }

        // Get table (validate it exists)
        Long finalTableId = tableId != null ? tableId : 1L;
        tableRepository.findById(finalTableId)
                .orElseThrow(() -> new RuntimeException("Table not found: " + finalTableId));

        // Get available menu items
        List<MenuItem> menuItems = menuItemRepository.findByRestaurantIdAndIsAvailable(
                DEFAULT_RESTAURANT_ID, true);

        if (menuItems.isEmpty()) {
            throw new RuntimeException("No menu items available. Please seed demo data first.");
        }

        // Select random items (1-3 items)
        int itemCount = Math.min(random.nextInt(3) + 1, menuItems.size());
        List<OrderItem> orderItems = new ArrayList<>();
        long totalCents = 0L;

        for (int i = 0; i < itemCount; i++) {
            MenuItem menuItem = menuItems.get(random.nextInt(menuItems.size()));
            int qty = random.nextInt(2) + 1; // 1-2 quantity

            OrderItem orderItem = new OrderItem();
            orderItem.setId(System.currentTimeMillis() + i);
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setQty(qty);
            orderItem.setPriceCents(menuItem.getPriceCents());
            orderItems.add(orderItem);

            totalCents += menuItem.getPriceCents() * qty;
        }

        // Create order
        Order order = new Order();
        order.setId(System.currentTimeMillis());
        order.setRestaurantId(DEFAULT_RESTAURANT_ID);
        order.setBranchId(DEFAULT_BRANCH_ID);
        order.setTableId(finalTableId);
        order.setGuestSessionId("dev-session-" + System.currentTimeMillis());
        order.setStatus(status);
        order.setTotalCents(totalCents);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setVersion(0L);
        order.setOrderItems(orderItems);
        order.setCreatedBy("dev-mode");

        // Save order with items
        order = orderRepository.saveWithItems(order, orderItems);

        logger.info("Dev Mode: Created mock order id={}, status={}, totalCents={}",
                order.getId(), order.getStatus(), order.getTotalCents());

        // Convert to DTO
        OrderResponseDTO orderDTO = convertToDTO(order);

        return new DevOrderMockResponse(
                "Dev Mode: Mock order created successfully",
                orderDTO,
                null // No token needed, use dev/auth/token endpoint
        );
    }

    /**
     * Force order status transition (bypasses business rules)
     * 
     * @param orderId  Order ID
     * @param toStatus Target status
     * @return Updated order
     */
    public OrderResponseDTO forceStatusTransition(Long orderId, String toStatus) {
        logger.info("Dev Mode: Force transitioning order id={} to status={}", orderId, toStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        String previousStatus = order.getStatus();

        // Force update status (bypass validation)
        order.setStatus(toStatus.toUpperCase());
        order.setUpdatedAt(Instant.now());
        order.setVersion(order.getVersion() + 1);

        order = orderRepository.save(order);

        logger.info("Dev Mode: Order status transitioned from {} to {}", previousStatus, order.getStatus());

        return convertToDTO(order);
    }

    /**
     * Create test scenario orders (kitchen test, waiter test, payment test)
     */
    public DevOrderMockResponse createTestScenario(String scenario) {
        logger.info("Dev Mode: Creating test scenario: {}", scenario);

        switch (scenario.toLowerCase()) {
            case "kitchen-test":
                return createKitchenTestScenario();
            case "waiter-test":
                return createWaiterTestScenario();
            case "payment-test":
                return createPaymentTestScenario();
            default:
                throw new RuntimeException("Unknown test scenario: " + scenario);
        }
    }

    /**
     * Create kitchen test scenario: orders in ORDERED and PREPARING status
     */
    private DevOrderMockResponse createKitchenTestScenario() {
        DevOrderMockResponse order1 = createMockOrder("ORDERED", 1L);
        createMockOrder("PREPARING", 2L); // Create second order but don't use it

        return new DevOrderMockResponse(
                "Dev Mode: Kitchen test scenario created (2 orders: ORDERED, PREPARING)",
                order1.getOrder(), // Return first order
                null);
    }

    /**
     * Create waiter test scenario: orders in PREPARED_WAITING status
     */
    private DevOrderMockResponse createWaiterTestScenario() {
        DevOrderMockResponse order = createMockOrder("PREPARED_WAITING", 1L);
        order.setMessage("Dev Mode: Waiter test scenario created (order in PREPARED_WAITING status)");
        return order;
    }

    /**
     * Create payment test scenario: order in SERVED status (ready for payment)
     */
    private DevOrderMockResponse createPaymentTestScenario() {
        DevOrderMockResponse order = createMockOrder("SERVED", 1L);
        order.setMessage("Dev Mode: Payment test scenario created (order in SERVED status, ready for payment)");
        return order;
    }

    /**
     * Convert Order entity to OrderResponseDTO
     */
    private OrderResponseDTO convertToDTO(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setRestaurantId(order.getRestaurantId());
        dto.setBranchId(order.getBranchId());
        dto.setTableId(order.getTableId());
        dto.setGuestSessionId(order.getGuestSessionId());
        dto.setStatus(order.getStatus());
        dto.setTotalCents(order.getTotalCents());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setCreatedBy(order.getCreatedBy());
        dto.setVersion(order.getVersion());

        // Convert OrderItems to OrderItemDTOs
        if (order.getOrderItems() != null) {
            List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                    .map(this::convertOrderItemToDTO)
                    .collect(Collectors.toList());
            dto.setItems(itemDTOs);
        }

        dto.setNotes("Dev Mode: Mock order");
        return dto;
    }

    /**
     * Convert OrderItem entity to OrderItemDTO
     */
    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setMenuItemId(orderItem.getMenuItemId());
        dto.setQty(orderItem.getQty());
        dto.setPriceCents(orderItem.getPriceCents());

        // Optionally set menu item name if available
        menuItemRepository.findById(orderItem.getMenuItemId())
                .ifPresent(menuItem -> dto.setMenuItemName(menuItem.getName()));

        return dto;
    }
}
