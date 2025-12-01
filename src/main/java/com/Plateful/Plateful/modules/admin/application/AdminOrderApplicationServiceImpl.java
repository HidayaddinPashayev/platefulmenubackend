package com.Plateful.Plateful.modules.admin.application;

import com.Plateful.Plateful.dto.OrderItemDTO;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.util.RequestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminOrderApplicationServiceImpl implements AdminOrderApplicationService {

    @Autowired
    private OrderRepositoryPort orderRepository;

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Autowired
    private TableRepositoryPort tableRepository;

    @Autowired
    private MenuItemRepositoryPort menuItemRepository;

    @Override
    public List<OrderResponseDTO> listRestaurantOrders() {
        Long restaurantId = RequestContext.getRestaurantId();
        String role = RequestContext.getRole();

        if (restaurantId == null && !"ROLE_SUPERADMIN".equals(role)) {
            throw new UnauthorizedException("Restaurant context is required to list orders");
        }

        if (restaurantId == null) {
            return List.of();
        }

        return orderRepository.findByRestaurantId(restaurantId).stream()
                .sorted(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO completeOrder(Long orderId) {
        return orderApplicationService.updateOrderStatus(orderId, OrderStatus.COMPLETED.name());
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

        List<OrderItemDTO> items = order.getOrderItems() == null ? List.of()
                : order.getOrderItems().stream()
                .map(this::convertOrderItemToDTO)
                .collect(Collectors.toList());
        dto.setItems(items);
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
        MenuItem menuItem = menuItemRepository.findById(orderItem.getMenuItemId()).orElse(null);
        if (menuItem != null) {
            dto.setMenuItemName(menuItem.getName());
        }
        return dto;
    }
}

