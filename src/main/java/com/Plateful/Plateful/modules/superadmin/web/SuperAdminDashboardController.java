package com.Plateful.Plateful.modules.superadmin.web;

import com.Plateful.Plateful.dto.AdminSummaryDTO;
import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.FinancialAnalyticsRequest;
import com.Plateful.Plateful.dto.FinancialAnalyticsResponse;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.PosSessionDTO;
import com.Plateful.Plateful.dto.PosSessionOverrideRequest;
import com.Plateful.Plateful.dto.SuperAdminBranchRequest;
import com.Plateful.Plateful.dto.SuperAdminBranchResponse;
import com.Plateful.Plateful.dto.SuperAdminUserRequest;
import com.Plateful.Plateful.dto.SuperAdminUserResponse;
import com.Plateful.Plateful.dto.ResetPasswordRequest;
import com.Plateful.Plateful.dto.ResetPasswordResponse;
import com.Plateful.Plateful.dto.SuperAdminUserUpdateRequest;
import com.Plateful.Plateful.dto.RestaurantSummaryDTO;
import com.Plateful.Plateful.dto.TableSummaryDTO;
import com.Plateful.Plateful.modules.superadmin.application.SuperAdminDashboardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/superadmin")
public class SuperAdminDashboardController {

    private final SuperAdminDashboardService dashboardService;

    public SuperAdminDashboardController(SuperAdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/restaurant")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<RestaurantSummaryDTO> getRestaurant() {
        return ResponseEntity.ok(dashboardService.getCurrentRestaurant());
    }

    @GetMapping("/admins")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<AdminSummaryDTO>> listAdmins() {
        return ResponseEntity.ok(dashboardService.getRestaurantAdmins());
    }

    @GetMapping("/branches")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<BranchSummaryDTO>> listBranches() {
        return ResponseEntity.ok(dashboardService.getRestaurantBranches());
    }

    @GetMapping("/branches/{branchId}")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<SuperAdminBranchResponse> getBranch(@PathVariable Long branchId) {
        return ResponseEntity.ok(dashboardService.getBranch(branchId));
    }

    @PostMapping("/branches")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<SuperAdminBranchResponse> createBranch(@Valid @RequestBody SuperAdminBranchRequest request) {
        SuperAdminBranchResponse response = dashboardService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/branches/{branchId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPERADMIN','ROLE_ADMIN')")
    public ResponseEntity<SuperAdminBranchResponse> updateBranch(@PathVariable Long branchId,
                                                                 @Valid @RequestBody SuperAdminBranchRequest request) {
        return ResponseEntity.ok(dashboardService.updateBranch(branchId, request));
    }

    @DeleteMapping("/branches/{branchId}")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<Void> deleteBranch(@PathVariable Long branchId) {
        dashboardService.deleteBranch(branchId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/menu")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<MenuItemSummaryDTO>> listMenu() {
        return ResponseEntity.ok(dashboardService.getRestaurantMenu());
    }

    @GetMapping("/tables")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<TableSummaryDTO>> listTables() {
        return ResponseEntity.ok(dashboardService.getRestaurantTables());
    }

    @GetMapping("/branches/{branchId}/users")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<SuperAdminUserResponse>> listUsers(@PathVariable Long branchId) {
        return ResponseEntity.ok(dashboardService.listUsers(branchId));
    }

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<SuperAdminUserResponse> createUser(@Valid @RequestBody SuperAdminUserRequest request) {
        SuperAdminUserResponse response = dashboardService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update user by email (Multi-tenant: email URL encoded in path)
     * PUT /api/superadmin/users/{email}
     */
    @PutMapping("/users/{email:.+}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPERADMIN','ROLE_ADMIN')")
    public ResponseEntity<SuperAdminUserResponse> updateUser(@PathVariable String email,
                                                             @Valid @RequestBody SuperAdminUserUpdateRequest request) {
        // Decode email if URL encoded
        String decodedEmail = java.net.URLDecoder.decode(email, java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok(dashboardService.updateUser(decodedEmail, request));
    }

    /**
     * Delete user by email (Multi-tenant: email URL encoded in path)
     * DELETE /api/superadmin/users/{email}
     */
    @DeleteMapping("/users/{email:.+}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPERADMIN','ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable String email) {
        // Decode email if URL encoded
        String decodedEmail = java.net.URLDecoder.decode(email, java.nio.charset.StandardCharsets.UTF_8);
        dashboardService.deleteUser(decodedEmail);
        return ResponseEntity.noContent().build();
    }

    /**
     * Reset password for admin by adminUserId
     * POST /api/superadmin/admins/{adminId}/reset-password
     * Request body: { "newPassword": "Example123!" }
     */
    @PostMapping("/admins/{adminId}/reset-password")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<ResetPasswordResponse> resetAdminPassword(
            @PathVariable Long adminId,
            @Valid @RequestBody ResetPasswordRequest request) {
        ResetPasswordResponse response = dashboardService.resetAdminPassword(adminId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/analytics/query")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<FinancialAnalyticsResponse> getFinancialAnalytics(
            @Valid @RequestBody FinancialAnalyticsRequest request) {
        FinancialAnalyticsResponse response = dashboardService.getFinancialAnalytics(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<List<PosSessionDTO>> getActiveSessions(@RequestParam(required = false) Long branchId) {
        return ResponseEntity.ok(dashboardService.getActiveSessions(branchId));
    }

    @PostMapping("/sessions/override")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<PosSessionDTO> overrideSession(@Valid @RequestBody PosSessionOverrideRequest request) {
        return ResponseEntity.ok(dashboardService.overrideSession(request));
    }
}


