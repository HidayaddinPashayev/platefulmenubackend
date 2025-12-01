package com.Plateful.Plateful.modules.order.web;

import com.Plateful.Plateful.dto.*;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import com.Plateful.Plateful.modules.order.application.OrderLogApplicationService;
import com.Plateful.Plateful.util.InMemoryRateLimiter;
import com.Plateful.Plateful.exception.TooManyRequestsException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderWebController {

    @Autowired
    private OrderApplicationService orderService;

    @Autowired
    private InMemoryRateLimiter rateLimiter;

    @Autowired
    private OrderLogApplicationService orderLogService;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO orderRequest) {
        String guestKey = "guest:"
                + (orderRequest.getGuestSessionId() != null ? orderRequest.getGuestSessionId() : "anonymous");
        if (!rateLimiter.allow(guestKey)) {
            throw new TooManyRequestsException("Too many orders from this session. Please try again later.");
        }
        OrderResponseDTO response = orderService.createOrder(orderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrder(
            @PathVariable Long orderId,
            @RequestParam(value = "guestSessionId", required = false) String guestSessionId) {
        OrderResponseDTO response = orderService.getOrderById(orderId, guestSessionId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> updateOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderRequestDTO orderRequest) {
        OrderResponseDTO response = orderService.updateOrder(orderId, orderRequest);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        OrderResponseDTO response = orderService.updateOrderStatus(orderId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<java.util.List<OrderResponseDTO>> getOrdersBySession(
            @PathVariable String sessionId) {
        java.util.List<OrderResponseDTO> response = orderService.getOrdersBySessionId(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersBySessionParam(
            @RequestParam(value = "sessionId", required = false) String sessionId) {
        if (sessionId != null && !sessionId.isEmpty()) {
            List<OrderResponseDTO> response = orderService.getOrdersBySessionId(sessionId);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{orderId}/logs")
    public ResponseEntity<List<OrderLogResponseDTO>> getOrderLogs(@PathVariable Long orderId) {
        List<OrderLogResponseDTO> response = orderLogService.getOrderLogs(orderId);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(
            @PathVariable Long orderId,
            @RequestBody CancelOrderRequest request) {
        OrderResponseDTO response = orderService.cancelOrder(orderId,
                request != null ? request.getCustomerId() : null,
                request != null ? request.getGuestSessionId() : null);
        return ResponseEntity.ok(response);
    }
}
