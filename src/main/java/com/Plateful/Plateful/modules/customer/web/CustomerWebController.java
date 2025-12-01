package com.Plateful.Plateful.modules.customer.web;

import com.Plateful.Plateful.dto.MenuItemDTO;
import com.Plateful.Plateful.dto.OrderItemDTO;
import com.Plateful.Plateful.dto.OrderRequestDTO;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.dto.SessionRequestDTO;
import com.Plateful.Plateful.dto.SessionResponseDTO;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.customer.dto.CreateOrderRequest;
import com.Plateful.Plateful.modules.customer.dto.CreateOrderRequest.OrderItemRequest;
import com.Plateful.Plateful.modules.customer.dto.StartSessionRequest;
import com.Plateful.Plateful.modules.customer.dto.StartSessionResponse;
import com.Plateful.Plateful.modules.menu.application.MenuApplicationService;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Controller that exposes the customer-facing QR menu, session, and order endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class CustomerWebController {

    private final SessionApplicationService sessionService;
    private final MenuApplicationService menuService;
    private final OrderApplicationService orderService;
    private final BranchRepositoryPort branchRepository;
    private final TableRepositoryPort tableRepository;

    @PostMapping("/session/start")
    public ResponseEntity<StartSessionResponse> startSession(@Valid @RequestBody StartSessionRequest request) {
        SessionResponseDTO session = sessionService.startSession(toSessionRequest(request));
        StartSessionResponse response = new StartSessionResponse(session.getId(), session.getRestaurantId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/menu")
    public ResponseEntity<List<MenuItemDTO>> getMenu(@RequestParam("branchId") Long branchId,
                                                     @RequestParam("tableId") Long tableId) {
        Branch branch = resolveBranch(branchId);
        validateTableForBranch(tableId, branch);
        List<MenuItemDTO> menuItems = menuService.getAvailableMenuItems(branch.getRestaurantId());
        return ResponseEntity.ok(menuItems);
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Branch branch = resolveBranch(request.getBranchId());
        TableEntity table = validateTableForBranch(request.getTableId(), branch);
        OrderRequestDTO orderRequest = toOrderRequest(request, branch, table);
        OrderResponseDTO response = orderService.createOrder(orderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private SessionRequestDTO toSessionRequest(StartSessionRequest request) {
        return new SessionRequestDTO(request.getBranchId(), request.getTableId(), null);
    }

    private OrderRequestDTO toOrderRequest(CreateOrderRequest request, Branch branch, TableEntity table) {
        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setBranchId(branch.getId());
        orderRequest.setRestaurantId(branch.getRestaurantId());
        orderRequest.setTableId(table.getId());
        orderRequest.setGuestSessionId(request.getGuestSessionId());
        orderRequest.setItems(request.getItems().stream()
                .map(this::toOrderItemDTO)
                .collect(Collectors.toList()));
        return orderRequest;
    }

    private OrderItemDTO toOrderItemDTO(OrderItemRequest itemRequest) {
        return new OrderItemDTO(itemRequest.getMenuItemId(), itemRequest.getQty(), null, null);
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

    private TableEntity validateTableForBranch(Long tableId, Branch branch) {
        if (tableId == null) {
            throw new BadRequestException("Table ID is required");
        }
        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
        if (table.getBranchId() == null) {
            throw new BadRequestException("Table " + tableId + " is not assigned to a branch");
        }
        if (!Objects.equals(table.getBranchId(), branch.getId())) {
            throw new BadRequestException("Table " + tableId + " does not belong to branch " + branch.getId());
        }
        if (table.getRestaurantId() == null) {
            throw new BadRequestException("Table " + tableId + " is not associated with a restaurant");
        }
        if (!Objects.equals(table.getRestaurantId(), branch.getRestaurantId())) {
            throw new BadRequestException("Table " + tableId + " does not belong to restaurant " + branch.getRestaurantId());
        }
        return table;
    }
}

