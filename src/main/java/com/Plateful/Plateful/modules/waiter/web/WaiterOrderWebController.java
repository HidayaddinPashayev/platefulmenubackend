package com.Plateful.Plateful.modules.waiter.web;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.modules.waiter.application.WaiterOrderApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/waiter/orders")
public class WaiterOrderWebController {

    @Autowired
    private WaiterOrderApplicationService waiterOrderApplicationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'SUPERADMIN')")
    public ResponseEntity<List<OrderResponseDTO>> listOrdersForBranch() {
        Long branchId = RequestContext.getBranchId();
        if (branchId == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(waiterOrderApplicationService.listBranchOrders());
    }

    @PostMapping("/{orderId}/serve")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'SUPERADMIN')")
    public ResponseEntity<OrderResponseDTO> serveOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(waiterOrderApplicationService.serveOrder(orderId));
    }
}

