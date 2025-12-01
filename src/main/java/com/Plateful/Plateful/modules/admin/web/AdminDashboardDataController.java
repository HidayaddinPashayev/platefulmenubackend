package com.Plateful.Plateful.modules.admin.web;

import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.TableSummaryDTO;
import com.Plateful.Plateful.dto.WaiterSummaryDTO;
import com.Plateful.Plateful.modules.admin.application.AdminDashboardDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardDataController {

    private final AdminDashboardDataService adminDashboardDataService;

    public AdminDashboardDataController(AdminDashboardDataService adminDashboardDataService) {
        this.adminDashboardDataService = adminDashboardDataService;
    }

    @GetMapping("/branches/my")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    public ResponseEntity<BranchSummaryDTO> getMyBranch() {
        return ResponseEntity.ok(adminDashboardDataService.getMyBranch());
    }

    @GetMapping("/tables/my")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    public ResponseEntity<List<TableSummaryDTO>> getMyTables() {
        return ResponseEntity.ok(adminDashboardDataService.getMyTables());
    }

    @GetMapping("/waiters/my")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    public ResponseEntity<List<WaiterSummaryDTO>> getMyWaiters() {
        return ResponseEntity.ok(adminDashboardDataService.getMyWaiters());
    }

    @GetMapping("/menu")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    public ResponseEntity<List<MenuItemSummaryDTO>> getMenu() {
        return ResponseEntity.ok(adminDashboardDataService.getRestaurantMenu());
    }
}

