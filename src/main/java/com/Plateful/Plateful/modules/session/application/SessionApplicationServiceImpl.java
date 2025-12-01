package com.Plateful.Plateful.modules.session.application;

import com.Plateful.Plateful.dto.SessionRequestDTO;
import com.Plateful.Plateful.dto.SessionResponseDTO;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import com.Plateful.Plateful.modules.order.domain.OrderStatusTransitionValidator;
import com.Plateful.Plateful.modules.order.domain.OrderUpdateEvent;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.orderlog.application.OrderLogApplicationService;
import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.modules.session.domain.SessionSummary;
import com.Plateful.Plateful.modules.session.domain.port.SessionRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.util.OrderUpdatePublisher;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionApplicationServiceImpl implements SessionApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(SessionApplicationServiceImpl.class);

    private final SessionRepositoryPort sessionRepository;

    private final OrderRepositoryPort orderRepository;

    private final OrderLogApplicationService orderLogService;

    private final OrderStatusTransitionValidator statusTransitionValidator;

    private final OrderUpdatePublisher orderUpdatePublisher;

    private final TableRepositoryPort tableRepository;

    private final BranchRepositoryPort branchRepository;

    @Override
    public SessionResponseDTO startSession(SessionRequestDTO request) {
        validateRequest(request);
        Branch branch = resolveBranch(request.getBranchId());
        TableEntity table = loadTable(request, branch);
        Optional<DiningSession> existing = sessionRepository.findActiveByTableId(table.getId());
        if (existing.isPresent()) {
            DiningSession activeSession = existing.get();
            sessionRepository.setActiveSessionForTable(table.getId(), activeSession.getId());
            boolean isOwner = isOwner(request, activeSession);
            return toResponse(activeSession, isOwner);
        }

        Instant now = Instant.now();
        String sessionOwnerId = resolveSessionOwnerId(request);
        DiningSession session = new DiningSession(
                UUID.randomUUID().toString(),
                table.getRestaurantId(),
                table.getBranchId() != null ? table.getBranchId() : request.getBranchId(),
                table.getId(),
                sessionOwnerId,
                true,
                now,
                null,
                null
        );

        sessionRepository.save(session);
        sessionRepository.setActiveSessionForTable(table.getId(), session.getId());
        return toResponse(session, true);
    }

    @Override
    public SessionResponseDTO joinSession(SessionRequestDTO request) {
        validateRequest(request);
        Branch branch = resolveBranch(request.getBranchId());
        TableEntity table = loadTable(request, branch);
        Optional<DiningSession> existing = sessionRepository.findActiveByTableId(table.getId());
        if (existing.isPresent()) {
            DiningSession activeSession = existing.get();
            sessionRepository.setActiveSessionForTable(table.getId(), activeSession.getId());
            boolean isOwner = isOwner(request, activeSession);
            return toResponse(activeSession, isOwner);
        }
        return startSession(request);
    }

    @Override
    public SessionResponseDTO closeSession(String sessionId) {
        DiningSession existing = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with ID: " + sessionId));
        DiningSession closed = closeSessionInternal(sessionId, existing, existing.getRestaurantId(),
                existing.getBranchId(), OrderStatusTransitionValidator.ROLE_SYSTEM);
        return toResponse(closed);
    }

    @Override
    public SessionResponseDTO getCurrentSession(Long tableId) {
        if (tableId == null) {
            throw new BadRequestException("Table ID is required");
        }
        return sessionRepository.findActiveByTableId(tableId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Active session not found for table " + tableId));
    }

    @Override
    public SessionResponseDTO getSessionById(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new BadRequestException("Session ID is required");
        }
        return sessionRepository.findById(sessionId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with ID: " + sessionId));
    }

    @Override
    public void closeSession(String sessionId, Long restaurantId, Long branchId, String closedBy) {
        closeSessionInternal(sessionId, null, restaurantId, branchId, closedBy);
    }

    private DiningSession closeSessionInternal(String sessionId,
                                               DiningSession existingSession,
                                               Long restaurantId,
                                               Long branchId,
                                               String closedBy) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }

        String actor = (closedBy == null || closedBy.isBlank())
                ? OrderStatusTransitionValidator.ROLE_SYSTEM
                : closedBy;

        DiningSession session = existingSession != null
                ? existingSession
                : sessionRepository.findById(sessionId)
                .orElse(new DiningSession(sessionId, restaurantId, branchId, null, null, true, Instant.now(), null, null));

        if (session.getRestaurantId() == null && restaurantId != null) {
            session.setRestaurantId(restaurantId);
        }
        if (session.getBranchId() == null && branchId != null) {
            session.setBranchId(branchId);
        }

        Instant now = Instant.now();
        session.setActive(false);
        session.setClosedAt(now);
        session.setClosedBy(actor);

        List<Order> orders = orderRepository.findByGuestSessionId(sessionId);
        List<Long> orderIds = new ArrayList<>();
        long totalAmount = 0L;

        if (orders != null) {
            for (Order order : orders) {
                if (order == null) {
                    continue;
                }
                orderIds.add(order.getId());
                totalAmount += order.getTotalCents() != null ? order.getTotalCents() : 0L;
                if (session.getTableId() == null && order.getTableId() != null) {
                    session.setTableId(order.getTableId());
                }

                OrderStatus currentStatus = OrderStatus.fromString(order.getStatus());
                if (currentStatus == null) {
                    logger.warn("Skipping status update for order {} due to null status", order.getId());
                    continue;
                }

                if (currentStatus != OrderStatus.COMPLETED) {
                    OrderStatus newStatus = OrderStatus.COMPLETED;
                    statusTransitionValidator.validate(currentStatus, newStatus, OrderStatusTransitionValidator.ROLE_SYSTEM);
                    order.setStatus(newStatus.name());
                    order.setUpdatedAt(now);
                    order.setVersion(order.getVersion() == null ? 1L : order.getVersion() + 1);
                    orderRepository.save(order);
                    orderLogService.logStatusChange(order.getId(), currentStatus, newStatus, actor,
                            "Session closed and archived");
                    publishUpdate(order, currentStatus, newStatus, actor);
                } else {
                    orderLogService.logStatusChange(order.getId(), currentStatus, currentStatus, actor,
                            "Session closed and archived (no status change)");
                }
            }
        }

        sessionRepository.save(session);
        if (session.getTableId() != null) {
            sessionRepository.clearActiveSessionForTable(session.getTableId());
        }

        SessionSummary summary = new SessionSummary(
                sessionId,
                session.getRestaurantId(),
                session.getBranchId(),
                session.getTableId(),
                session.getClosedAt(),
                actor,
                orderIds.size(),
                totalAmount,
                orderIds);

        sessionRepository.saveClosedSummary(summary);
        return session;
    }

    private void validateRequest(SessionRequestDTO request) {
        if (request == null) {
            throw new BadRequestException("Session request is required");
        }
        if (request.getBranchId() == null) {
            throw new BadRequestException("Branch ID is required");
        }
        if (request.getTableId() == null) {
            throw new BadRequestException("Table ID is required");
        }
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch ID is required");
        }
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + branchId));
        if (branch.getRestaurantId() == null) {
            throw new BadRequestException("Branch " + branchId + " is not associated with a restaurant");
        }
        return branch;
    }

    private TableEntity loadTable(SessionRequestDTO request, Branch branch) {
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + request.getTableId()));

        Long tableBranchId = table.getBranchId();
        if (tableBranchId == null) {
            throw new BadRequestException("Table " + table.getId() + " is not assigned to a branch");
        }
        if (!Objects.equals(tableBranchId, branch.getId())) {
            throw new BadRequestException("Table " + table.getId() + " does not belong to branch " + branch.getId());
        }

        Long tableRestaurantId = table.getRestaurantId();
        if (tableRestaurantId == null) {
            throw new BadRequestException("Table " + table.getId() + " is not associated with a restaurant");
        }
        if (!Objects.equals(tableRestaurantId, branch.getRestaurantId())) {
            throw new BadRequestException("Table " + table.getId() + " does not belong to restaurant " + branch.getRestaurantId());
        }

        return table;
    }

    private SessionResponseDTO toResponse(DiningSession session) {
        return toResponse(session, false);
    }

    private SessionResponseDTO toResponse(DiningSession session, boolean isOwner) {
        if (session == null) {
            return null;
        }
        return new SessionResponseDTO(
                session.getId(),
                session.getBranchId(),
                session.getTableId(),
                session.getRestaurantId(),
                session.isActive(),
                session.getOpenedAt(),
                session.getClosedAt(),
                session.getSessionOwnerId(),
                isOwner
        );
    }

    private void publishUpdate(Order order, OrderStatus previousStatus, OrderStatus newStatus, String changedBy) {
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
                    .changedByRole(OrderStatusTransitionValidator.ROLE_SYSTEM)
                    .timestamp(Instant.now())
                    .build();
            orderUpdatePublisher.publish(event);
        } catch (Exception ex) {
            logger.warn("Failed to broadcast session update for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    private boolean isOwner(SessionRequestDTO request, DiningSession activeSession) {
        if (request == null || activeSession == null) {
            return false;
        }
        return StringUtils.hasText(request.getSessionOwnerId())
                && StringUtils.hasText(activeSession.getSessionOwnerId())
                && request.getSessionOwnerId().equals(activeSession.getSessionOwnerId());
    }

    private String resolveSessionOwnerId(SessionRequestDTO request) {
        if (request == null) {
            return UUID.randomUUID().toString();
        }
        if (StringUtils.hasText(request.getSessionOwnerId())) {
            String normalized = request.getSessionOwnerId().trim();
            request.setSessionOwnerId(normalized);
            return normalized;
        }
        String generated = UUID.randomUUID().toString();
        request.setSessionOwnerId(generated);
        return generated;
    }
}
