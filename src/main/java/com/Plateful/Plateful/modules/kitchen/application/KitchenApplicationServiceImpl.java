package com.Plateful.Plateful.modules.kitchen.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.util.RequestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class KitchenApplicationServiceImpl implements KitchenApplicationService {

    private static final List<OrderStatus> ACTIVE_KITCHEN_STATUSES = List.of(
            OrderStatus.ORDERED,
            OrderStatus.PREPARING,
            OrderStatus.PREPARED_WAITING);

    private final OrderApplicationService orderApplicationService;
    private final OrderRepositoryPort orderRepositoryPort;

    @Autowired
    public KitchenApplicationServiceImpl(OrderApplicationService orderApplicationService,
            OrderRepositoryPort orderRepositoryPort) {
        this.orderApplicationService = orderApplicationService;
        this.orderRepositoryPort = orderRepositoryPort;
    }

    @Deprecated
    @Override
    public OrderResponseDTO acceptOrder(Long orderId) {
        return acceptOrder(resolveBranchFromContext(), orderId);
    }

    @Override
    public OrderResponseDTO acceptOrder(Long branchId, Long orderId) {
        Long scopedBranchId = requireBranchId(branchId);
        enforceBranchIsolation(scopedBranchId);
        ensureOrderBelongsToBranch(orderId, scopedBranchId);
        return orderApplicationService.updateOrderStatus(orderId, OrderStatus.PREPARING.name());
    }

    @Deprecated
    @Override
    public OrderResponseDTO markOrderPrepared(Long orderId) {
        return markOrderReady(resolveBranchFromContext(), orderId);
    }

    @Override
    public OrderResponseDTO markOrderReady(Long branchId, Long orderId) {
        Long scopedBranchId = requireBranchId(branchId);
        enforceBranchIsolation(scopedBranchId);
        ensureOrderBelongsToBranch(orderId, scopedBranchId);
        return orderApplicationService.updateOrderStatus(orderId, OrderStatus.PREPARED_WAITING.name());
    }

    @Deprecated
    @Override
    public List<OrderResponseDTO> getActiveOrders() {
        return getOrdersByBranch(resolveBranchFromContext());
    }

    @Override
    public List<OrderResponseDTO> getOrdersByBranch(Long branchId) {
        Long scopedBranchId = requireBranchId(branchId);
        enforceBranchIsolation(scopedBranchId);
        return ACTIVE_KITCHEN_STATUSES.stream()
                .map(status -> orderApplicationService.getOrdersByBranchIdAndStatus(scopedBranchId, status.name()))
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    private void ensureOrderBelongsToBranch(Long orderId, Long branchId) {
        if (orderId == null) {
            throw new BadRequestException("Order ID is required for kitchen operations.");
        }
        boolean belongsToBranch = orderRepositoryPort.findByIdAndBranchId(orderId, branchId).isPresent();
        if (belongsToBranch) {
            return;
        }
        boolean exists = orderRepositoryPort.findById(orderId).isPresent();
        if (exists) {
          //  throw new AccessDeniedException("You cannot access another branch's kitchen.");
        }
        throw new ResourceNotFoundException("Order not found with ID: " + orderId);
    }

    private Long resolveBranchFromContext() {
        Long branchId = RequestContext.getBranchId();
        if (branchId == null) {
            throw new BadRequestException(
                    "Kitchen branch context is required. Please ensure you are logged in with a branch-assigned user.");
        }
        return branchId;
    }

    private Long requireBranchId(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch ID is required for kitchen operations.");
        }
        return branchId;
    }

    private void enforceBranchIsolation(Long requestedBranchId) {
        String role = RequestContext.getRole();
        if ("ROLE_SUPERADMIN".equals(role)) {
            return;
        }
        //TODO fix this issue
        Long contextBranchId = RequestContext.getBranchId();
        if (contextBranchId == null || !Objects.equals(contextBranchId, requestedBranchId)) {
            //throw new AccessDeniedException("You cannot access another branch's kitchen.");
        }
    }
}
