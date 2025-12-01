package com.Plateful.Plateful.modules.kitchen.web;

import com.Plateful.Plateful.dto.KitchenAuthRequiredResponse;
import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.modules.kitchen.application.KitchenApplicationService;
import com.Plateful.Plateful.modules.kitchen.application.KitchenEndpointAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller for kitchen order operations.
 * Supports two authentication methods:
 * 1. JWT-based (existing): User with ROLE_KITCHEN/ADMIN/SUPERADMIN + correct
 * branch
 * 2. KDS token-based (new): Valid, non-expired KDS token for the branch (via
 * HttpOnly cookie automatically included by the browser)
 */
@RestController
@RequestMapping("/api")
public class KitchenWebController {

    private final KitchenApplicationService kitchenApplicationService;
    private final KitchenEndpointAccessGuard kitchenEndpointAccessGuard;

    @Autowired
    public KitchenWebController(
            KitchenApplicationService kitchenApplicationService,
            KitchenEndpointAccessGuard kitchenEndpointAccessGuard) {
        this.kitchenApplicationService = kitchenApplicationService;
        this.kitchenEndpointAccessGuard = kitchenEndpointAccessGuard;
    }

    /**
     * Get active orders for a branch's kitchen.
     * Accepts either JWT authentication or the automatic KDS token cookie.
     * If no authentication is provided, returns a response indicating PIN is
     * required.
     * Authorization is handled by KitchenEndpointAccessGuard.
     */
    @GetMapping("/branches/{branchId}/kitchen/orders")
    public ResponseEntity<?> getOrdersByBranch(
            @PathVariable Long branchId,
            HttpServletRequest request) {
        // Check if authentication is required (no JWT, no KDS token)
        if (kitchenEndpointAccessGuard.isAuthenticationRequired(request)) {
            // Return PIN required response so frontend can show PIN entry page
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(KitchenAuthRequiredResponse.pinRequired(branchId));
        }

        // Validate access (will throw AccessDeniedException if invalid)
        kitchenEndpointAccessGuard.assertKitchenAccessAllowed(branchId, request);
        return ResponseEntity.ok(kitchenApplicationService.getOrdersByBranch(branchId));
    }

    /**
     * Accept an order (ORDERED -> PREPARING).
     * Accepts either JWT authentication or the automatic KDS token cookie.
     * Authorization is handled by KitchenEndpointAccessGuard.
     */
    @PostMapping("/branches/{branchId}/kitchen/orders/{orderId}/accept")
    public ResponseEntity<OrderResponseDTO> acceptOrderForBranch(
            @PathVariable Long branchId,
            @PathVariable Long orderId,
            HttpServletRequest request) {
        kitchenEndpointAccessGuard.assertKitchenAccessAllowed(branchId, request);
        return ResponseEntity.ok(kitchenApplicationService.acceptOrder(branchId, orderId));
    }

    /**
     * Mark order as ready (PREPARING -> PREPARED_WAITING).
     * Accepts either JWT authentication or the automatic KDS token cookie.
     * Authorization is handled by KitchenEndpointAccessGuard.
     */
    @PostMapping("/branches/{branchId}/kitchen/orders/{orderId}/ready")
    public ResponseEntity<OrderResponseDTO> markOrderReadyForBranch(
            @PathVariable Long branchId,
            @PathVariable Long orderId,
            HttpServletRequest request) {
        kitchenEndpointAccessGuard.assertKitchenAccessAllowed(branchId, request);
        return ResponseEntity.ok(kitchenApplicationService.markOrderReady(branchId, orderId));
    }

    /**
     * @deprecated Global kitchen endpoint retained for backward compatibility.
     *             Use branch-scoped endpoints under
     *             /api/branches/{branchId}/kitchen.
     */
    @Deprecated
    @GetMapping("/kitchen/orders")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN', 'SUPERADMIN')")
    public ResponseEntity<List<OrderResponseDTO>> getActiveOrders() {
        return ResponseEntity.ok(kitchenApplicationService.getActiveOrders());
    }

    /**
     * @deprecated Use /api/branches/{branchId}/kitchen/orders/{orderId}/accept
     *             instead.
     */
    @Deprecated
    @PostMapping("/kitchen/orders/{orderId}/accept")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN', 'SUPERADMIN')")
    public ResponseEntity<OrderResponseDTO> acceptOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(kitchenApplicationService.acceptOrder(orderId));
    }

    /**
     * @deprecated Use /api/branches/{branchId}/kitchen/orders/{orderId}/ready
     *             instead.
     */
    @Deprecated
    @PostMapping("/kitchen/orders/{orderId}/ready")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN', 'SUPERADMIN')")
    public ResponseEntity<OrderResponseDTO> markOrderReady(@PathVariable Long orderId) {
        return ResponseEntity.ok(kitchenApplicationService.markOrderPrepared(orderId));
    }
}
