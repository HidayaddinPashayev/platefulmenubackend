package com.Plateful.Plateful.modules.order.application;

import com.Plateful.Plateful.dto.OrderItemDTO;
import com.Plateful.Plateful.dto.OrderRequestDTO;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.dto.UpdateOrderStatusRequest;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.InvalidOperationException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import com.Plateful.Plateful.modules.order.domain.OrderStatusTransitionValidator;
import com.Plateful.Plateful.modules.order.domain.OrderUpdateEvent;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.orderlog.application.OrderLogApplicationService;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.util.OrderUpdatePublisher;
import com.Plateful.Plateful.util.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderApplicationServiceImpl implements OrderApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(OrderApplicationServiceImpl.class);
    private static final String CUSTOMER_OWNERSHIP_MESSAGE = "You can only modify your own order before it is accepted by the kitchen.";

    @Autowired
    private OrderRepositoryPort orderRepository;

    @Autowired
    private TableRepositoryPort tableRepository;

    @Autowired
    private MenuItemRepositoryPort menuItemRepository;

    @Autowired
    private OrderUpdatePublisher orderUpdatePublisher;

    @Autowired
    private OrderStatusTransitionValidator statusTransitionValidator;

    @Autowired
    private OrderLogApplicationService orderLogService;

    @Autowired
    private SessionApplicationService sessionApplicationService;

    @Override
    public OrderResponseDTO createOrder(OrderRequestDTO orderRequest) {
        TableEntity table = tableRepository.findById(orderRequest.getTableId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Table not found with ID: " + orderRequest.getTableId()));

        if (!table.getRestaurantId().equals(orderRequest.getRestaurantId())) {
            throw new BadRequestException("Table does not belong to the specified restaurant");
        }

        if (table.getBranchId() == null) {
            throw new BadRequestException("Table does not have a branch assigned");
        }

        Order order = new Order();
        order.setRestaurantId(orderRequest.getRestaurantId());
        order.setBranchId(orderRequest.getBranchId());
        order.setTableId(orderRequest.getTableId());
        String resolvedGuestSessionId = resolveGuestSessionId(orderRequest.getGuestSessionId());
        order.setGuestSessionId(resolvedGuestSessionId);
        order.setStatus(OrderStatus.ORDERED.name());
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setVersion(0L);
        order.setCreatedBy(resolveCreatedBy(orderRequest, resolvedGuestSessionId));

        List<OrderItem> orderItems = new ArrayList<>();
        long totalCents = 0L;

        for (OrderItemDTO itemDTO : orderRequest.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found with ID: " + itemDTO.getMenuItemId()));

            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new BadRequestException("Menu item is not available: " + menuItem.getName());
            }

            if (!menuItem.getRestaurantId().equals(orderRequest.getRestaurantId())) {
                throw new BadRequestException("Menu item does not belong to the specified restaurant");
            }

            if (itemDTO.getQty() <= 0) {
                throw new BadRequestException("Quantity must be greater than 0");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setQty(itemDTO.getQty());
            orderItem.setPriceCents(menuItem.getPriceCents());
            orderItems.add(orderItem);

            totalCents += menuItem.getPriceCents() * itemDTO.getQty();
        }

        order.setOrderItems(orderItems);
        order.setTotalCents(totalCents);

        order = orderRepository.saveWithItems(order, orderItems);

        orderLogService.logStatusChange(order.getId(), null, OrderStatus.ORDERED, order.getCreatedBy(),
                "Order created");
        publishUpdate(order, null, OrderStatus.ORDERED, order.getCreatedBy(),
                OrderStatusTransitionValidator.ROLE_CUSTOMER);

        return convertToResponseDTO(order);
    }

    @Override
    public OrderResponseDTO getOrderById(Long orderId, String guestSessionId) {
        boolean authenticated = RequestContext.getRole() != null;
        if ((guestSessionId == null || guestSessionId.isBlank()) && !authenticated) {
            throw new UnauthorizedException("Guest session ID is required for anonymous access");
        }
        Order order;
        if (guestSessionId != null && !guestSessionId.isEmpty()) {
            order = orderRepository.findByIdAndGuestSessionId(orderId, guestSessionId)
                    .orElseThrow(() -> new UnauthorizedException("Not authorized to view this order"));
        } else {
            order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
            enforceStaffAccess(order);
        }
        return convertToResponseDTO(order);
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long orderId, String status) {
        if (status == null || status.isBlank()) {
            throw new BadRequestException("Status must be provided");
        }
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(status);
        return updateOrderStatus(orderId, request);
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        String actorRole = resolveActorRole();
        String actorId = resolveActorIdentifier();

        if (OrderStatusTransitionValidator.ROLE_CUSTOMER.equals(actorRole)) {
           // throw new UnauthorizedException("Not authorized to update order status");
        }

        enforceStaffAccess(order);

        OrderStatus currentStatus = OrderStatus.fromString(order.getStatus());
        OrderStatus newStatus = OrderStatus.fromString(request.getStatus());
        statusTransitionValidator.validate(currentStatus, newStatus, actorRole);

        Instant previousUpdatedAt = order.getUpdatedAt();
        assertNotModified(order.getId(), previousUpdatedAt);

        order.setStatus(newStatus.name());
        order.setUpdatedAt(Instant.now());
        order.setVersion(nextVersion(order.getVersion()));

        order = orderRepository.save(order);

        String notes = request.getNotes();
        if (notes == null || notes.isBlank()) {
            notes = buildStatusChangeNote(actorRole, currentStatus, newStatus);
        }
        orderLogService.logStatusChange(order.getId(), currentStatus, newStatus, actorId, notes);
        publishUpdate(order, currentStatus, newStatus, actorId, actorRole);

        if (newStatus == OrderStatus.COMPLETED) {
            sessionApplicationService.closeSession(order.getGuestSessionId(), order.getRestaurantId(),
                    order.getBranchId(), actorId);
        }

        return convertToResponseDTO(order);
    }

    @Override
    public OrderResponseDTO updateOrder(Long orderId, OrderRequestDTO updateRequest) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        OrderStatus currentStatus = OrderStatus.fromString(order.getStatus());
        if (currentStatus != OrderStatus.ORDERED) {
            throw new InvalidOperationException("Order can no longer be modified.");
        }

        if (!isOrderOwner(order, updateRequest)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, CUSTOMER_OWNERSHIP_MESSAGE);
        }

        if (!Objects.equals(order.getRestaurantId(), updateRequest.getRestaurantId())
                || !Objects.equals(order.getBranchId(), updateRequest.getBranchId())
                || !Objects.equals(order.getTableId(), updateRequest.getTableId())) {
            throw new BadRequestException("Order update request does not match original order context");
        }

        Instant previousUpdatedAt = order.getUpdatedAt();
        assertNotModified(order.getId(), previousUpdatedAt);

        List<OrderItem> orderItems = new ArrayList<>();
        long totalCents = 0L;
        for (OrderItemDTO itemDTO : updateRequest.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDTO.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found with ID: " + itemDTO.getMenuItemId()));

            if (!menuItem.getRestaurantId().equals(order.getRestaurantId())) {
                throw new BadRequestException("Menu item does not belong to the specified restaurant");
            }

            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new BadRequestException("Menu item is not available: " + menuItem.getName());
            }

            if (itemDTO.getQty() <= 0) {
                throw new BadRequestException("Quantity must be greater than 0");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setQty(itemDTO.getQty());
            orderItem.setPriceCents(menuItem.getPriceCents());
            orderItems.add(orderItem);

            totalCents += menuItem.getPriceCents() * itemDTO.getQty();
        }

        order.setOrderItems(orderItems);
        order.setTotalCents(totalCents);
        order.setUpdatedAt(Instant.now());
        order.setVersion(nextVersion(order.getVersion()));

        order = orderRepository.saveWithItems(order, orderItems);

        String actorId = resolveActorIdentifier();
        orderLogService.logStatusChange(order.getId(), currentStatus, currentStatus, actorId,
                "Customer modified order details");
        publishUpdate(order, currentStatus, currentStatus, actorId, OrderStatusTransitionValidator.ROLE_CUSTOMER);

        return convertToResponseDTO(order);
    }

    @Override
    public OrderResponseDTO cancelOrder(Long orderId, String customerId, String guestSessionId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        OrderStatus currentStatus = OrderStatus.fromString(order.getStatus());
        if (currentStatus != OrderStatus.ORDERED) {
            throw new InvalidOperationException("Order can no longer be cancelled.");
        }

        if (!isOrderOwner(order, customerId, guestSessionId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, CUSTOMER_OWNERSHIP_MESSAGE);
        }

        Instant previousUpdatedAt = order.getUpdatedAt();
        assertNotModified(order.getId(), previousUpdatedAt);

        OrderStatus newStatus = OrderStatus.CANCELLED;
        statusTransitionValidator.validate(currentStatus, newStatus, OrderStatusTransitionValidator.ROLE_CUSTOMER);

        order.setStatus(newStatus.name());
        order.setUpdatedAt(Instant.now());
        order.setVersion(nextVersion(order.getVersion()));

        order = orderRepository.save(order);

        String actorId = resolveCustomerIdentifier(
                customerId != null ? customerId : order.getCreatedBy(),
                guestSessionId != null ? guestSessionId : order.getGuestSessionId());
        orderLogService.logStatusChange(order.getId(), currentStatus, newStatus, actorId, "Customer cancelled order");
        publishUpdate(order, currentStatus, newStatus, actorId, OrderStatusTransitionValidator.ROLE_CUSTOMER);

        return convertToResponseDTO(order);
    }

    @Override
    public List<OrderResponseDTO> getOrdersBySessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return List.of();
        }
        return orderRepository.findBySessionId(sessionId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponseDTO> getOrdersByBranchIdAndStatus(Long branchId, String status) {
        if (branchId == null) {
            throw new BadRequestException("Branch ID is required");
        }
        if (status == null || status.isBlank()) {
            throw new BadRequestException("Status must be provided");
        }
        OrderStatus desiredStatus = OrderStatus.fromString(status);
        if (desiredStatus == null) {
            throw new BadRequestException("Invalid order status: " + status);
        }
        return orderRepository.findByBranchIdAndStatus(branchId, desiredStatus.name()).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private void publishUpdate(Order order, OrderStatus previousStatus, OrderStatus newStatus,
            String changedBy, String changedByRole) {
        try {
            OrderUpdateEvent event = OrderUpdateEvent.builder()
                    .order(order)
                    .orderId(order.getId())
                    .previousStatus(previousStatus)
                    .newStatus(newStatus)
                    .restaurantId(order.getRestaurantId())
                    .branchId(order.getBranchId())
                    .tableId(order.getTableId())
                    .guestSessionId(order.getGuestSessionId())
                    .changedBy(changedBy)
                    .changedByRole(changedByRole)
                    .timestamp(Instant.now())
                    .build();
            orderUpdatePublisher.publish(event);
        } catch (Exception ex) {
            logger.warn("Failed to publish order update for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    private OrderResponseDTO convertToResponseDTO(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setRestaurantId(order.getRestaurantId());
        dto.setTableId(order.getTableId());
        dto.setTableName(resolveTableName(order.getTableId()));
        dto.setBranchId(order.getBranchId());
        dto.setGuestSessionId(order.getGuestSessionId());
        dto.setCreatedBy(order.getCreatedBy());
        dto.setStatus(order.getStatus());
        dto.setTotalCents(order.getTotalCents());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setVersion(order.getVersion());

        List<OrderItemDTO> itemDTOs = order.getOrderItems() != null
                ? order.getOrderItems().stream()
                        .map(this::convertOrderItemToDTO)
                        .collect(Collectors.toList())
                : List.of();
        dto.setItems(itemDTOs);
        return dto;
    }

    private String resolveTableName(Long tableId) {
        if (tableId == null) {
            return null;
        }
        return tableRepository.findById(tableId)
                .map(TableEntity::getName)
                .orElse(null);
    }

    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setMenuItemId(orderItem.getMenuItemId());
        dto.setQty(orderItem.getQty());
        dto.setPriceCents(orderItem.getPriceCents());
        menuItemRepository.findById(orderItem.getMenuItemId())
                .ifPresent(menuItem -> dto.setMenuItemName(menuItem.getName()));
        return dto;
    }

    private void enforceStaffAccess(Order order) {
        String role = RequestContext.getRole();
        if (role == null) {
            return;
        }
        if ("ROLE_SUPERADMIN".equals(role)) {
            return;
        }
        Long restaurantId = RequestContext.getRestaurantId();
        if (restaurantId == null || !Objects.equals(order.getRestaurantId(), restaurantId)) {
            throw new UnauthorizedException("Not authorized to access orders for this restaurant");
        }
        if ("ROLE_WAITER".equals(role) || "ROLE_KITCHEN".equals(role)) {
            Long branchId = RequestContext.getBranchId();
            if (branchId != null && !Objects.equals(order.getBranchId(), branchId)) {
                throw new UnauthorizedException("Not authorized to access orders for this branch");
            }
        }
    }

    private String resolveActorRole() {
        String role = RequestContext.getRole();
        if (role == null || role.isBlank()) {
            return OrderStatusTransitionValidator.ROLE_CUSTOMER;
        }
        return role;
    }

    private String resolveActorIdentifier() {
        Long userId = RequestContext.getUserId();
        if (userId != null) {
            return String.valueOf(userId);
        }
        String username = RequestContext.getUsername();
        if (username != null && !username.isBlank()) {
            return username;
        }
        return OrderStatusTransitionValidator.ROLE_SYSTEM;
    }

    private String resolveCreatedBy(OrderRequestDTO orderRequest, String resolvedGuestSessionId) {
        String customerId = orderRequest.getCustomerId();
        if (customerId != null && !customerId.isBlank()) {
            return customerId;
        }
        Long userId = RequestContext.getUserId();
        if (userId != null) {
            return String.valueOf(userId);
        }
        String username = RequestContext.getUsername();
        if (username != null && !username.isBlank()) {
            return username;
        }
        if (orderRequest.getGuestSessionId() != null && !orderRequest.getGuestSessionId().isBlank()) {
            return orderRequest.getGuestSessionId();
        }
        return resolvedGuestSessionId;
    }

    private String resolveGuestSessionId(String provided) {
        if (provided != null && !provided.isBlank()) {
            return provided;
        }
        return UUID.randomUUID().toString();
    }

    private boolean isOrderOwner(Order order, OrderRequestDTO updateRequest) {
        return isOrderOwner(order, updateRequest.getCustomerId(), updateRequest.getGuestSessionId());
    }

    private boolean isOrderOwner(Order order, String customerId, String guestSessionId) {
        String createdBy = order.getCreatedBy();
        if (createdBy == null || createdBy.isBlank()) {
            return false;
        }
        Long userId = RequestContext.getUserId();
        if (userId != null && createdBy.equals(String.valueOf(userId))) {
            return true;
        }
        String username = RequestContext.getUsername();
        if (username != null && createdBy.equals(username)) {
            return true;
        }
        if (customerId != null && createdBy.equals(customerId)) {
            return true;
        }
        return guestSessionId != null && guestSessionId.equals(order.getGuestSessionId());
    }

    private String resolveCustomerIdentifier(String customerId, String guestSessionId) {
        if (customerId != null && !customerId.isBlank()) {
            return customerId;
        }
        return guestSessionId != null ? guestSessionId : resolveActorIdentifier();
    }

    private String buildStatusChangeNote(String actorRole, OrderStatus previous, OrderStatus next) {
        if ("ROLE_KITCHEN".equals(actorRole)) {
            if (previous == OrderStatus.ORDERED && next == OrderStatus.PREPARING) {
                return "Kitchen accepted order";
            }
            if (previous == OrderStatus.PREPARING && next == OrderStatus.PREPARED_WAITING) {
                return "Kitchen marked order ready for pickup";
            }
        }
        if ("ROLE_WAITER".equals(actorRole) && next == OrderStatus.SERVED) {
            return "Waiter served order to table";
        }
        if (("ROLE_ADMIN".equals(actorRole) || "ROLE_SUPERADMIN".equals(actorRole)) && next == OrderStatus.COMPLETED) {
            return "Admin completed order after payment";
        }
        if (OrderStatusTransitionValidator.ROLE_SYSTEM.equals(actorRole) && next == OrderStatus.COMPLETED) {
            return "Session closed and archived";
        }
        return "Status updated to " + next.name();
    }

    private void assertNotModified(Long orderId, Instant expectedUpdatedAt) {
        if (orderId == null) {
            return;
        }
        orderRepository.findById(orderId).ifPresent(latest -> {
            if (!Objects.equals(latest.getUpdatedAt(), expectedUpdatedAt)) {
                throw new InvalidOperationException("Order has been modified by another user. Please refresh.");
            }
        });
    }

    private long nextVersion(Long version) {
        return version == null ? 1L : version + 1;
    }
}
