package com.Plateful.Plateful.modules.admin.web;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.modules.admin.application.AdminOrderApplicationService;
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
@RequestMapping("/api/admin/orders")
public class AdminOrderWebController {

    @Autowired
    private AdminOrderApplicationService adminOrderApplicationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<List<OrderResponseDTO>> listOrders() {
        return ResponseEntity.ok(adminOrderApplicationService.listRestaurantOrders());
    }

    @PostMapping("/{orderId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<OrderResponseDTO> completeOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(adminOrderApplicationService.completeOrder(orderId));
    }
}

