package com.Plateful.Plateful.modules.dev.web;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.modules.dev.dto.DevOrderMockResponse;
import com.Plateful.Plateful.modules.dev.service.DevOrderMockService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Dev Mode Order Mock Controller
 * Creates mock orders for testing with specific statuses and scenarios
 * 
 * DEV-ONLY: This controller is completely disabled in production via @Profile("dev")
 */
@RestController
@RequestMapping("/dev/orders")
@Profile("dev")
@RequiredArgsConstructor
public class DevOrdersController {

    private static final Logger logger = LoggerFactory.getLogger(DevOrdersController.class);

    private final DevOrderMockService devOrderMockService;

    /**
     * Create a mock order with specified status
     * 
     * POST /dev/orders/mock?status=ORDERED&tableId=1
     * 
     * @param status Order status (ORDERED, PREPARING, PREPARED_WAITING, SERVED, COMPLETED)
     * @param tableId Optional table ID (defaults to 1)
     * @return Mock order response
     */
    @PostMapping("/mock")
    public ResponseEntity<DevOrderMockResponse> createMockOrder(
            @RequestParam String status,
            @RequestParam(required = false) Long tableId) {
        
        logger.info("Dev Mode: Creating mock order - status={}, tableId={}", status, tableId);
        
        DevOrderMockResponse response = devOrderMockService.createMockOrder(status, tableId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Force order status transition (bypasses business rules)
     * 
     * POST /dev/orders/transition/{orderId}?toStatus=PREPARING
     * 
     * @param orderId Order ID
     * @param toStatus Target status
     * @return Updated order
     */
    @PostMapping("/transition/{orderId}")
    public ResponseEntity<OrderResponseDTO> forceStatusTransition(
            @PathVariable Long orderId,
            @RequestParam String toStatus) {
        
        logger.info("Dev Mode: Force transitioning order id={} to status={}", orderId, toStatus);
        
        OrderResponseDTO response = devOrderMockService.forceStatusTransition(orderId, toStatus);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Create test scenario orders (kitchen-test, waiter-test, payment-test)
     * 
     * POST /dev/orders/scenario/{scenario}
     * 
     * @param scenario Test scenario (kitchen-test, waiter-test, payment-test)
     * @return Mock order response
     */
    @PostMapping("/scenario/{scenario}")
    public ResponseEntity<DevOrderMockResponse> createTestScenario(@PathVariable String scenario) {
        logger.info("Dev Mode: Creating test scenario - scenario={}", scenario);
        
        DevOrderMockResponse response = devOrderMockService.createTestScenario(scenario);
        
        return ResponseEntity.ok(response);
    }
}

