package com.Plateful.Plateful.modules.platefuladmin.web;

import com.Plateful.Plateful.modules.platefuladmin.dto.CreateAdminForBranchRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.CreateRestaurantWithSuperAdminRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.RestaurantWithSuperAdminResponse;
import com.Plateful.Plateful.modules.platefuladmin.service.PlatefulAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Plateful Internal Admin Controller
 * Only active in "plateful-admin" profile
 * Endpoints for creating restaurants and superadmins
 */
@RestController
@RequestMapping("/api/plateful-admin")
@Profile("plateful-admin")
public class PlatefulAdminController {

    @Autowired
    private PlatefulAdminService platefulAdminService;

    /**
     * Create a restaurant with exactly one superadmin
     * POST /api/plateful-admin/restaurants
     * 
     * Enforces 1-to-1 relationship: Restaurant ↔ Superadmin
     */
    @PostMapping("/restaurants")
    public ResponseEntity<?> createRestaurantWithSuperAdmin(
            @Valid @RequestBody CreateRestaurantWithSuperAdminRequest request) {
        try {
            RestaurantWithSuperAdminResponse response = 
                platefulAdminService.createRestaurantWithSuperAdmin(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage(), "message", e.getMessage()));
        }
    }

    /**
     * Create an admin user for a specific branch
     * POST /api/plateful-admin/branches/{branchId}/admins
     */
    @PostMapping("/branches/{branchId}/admins")
    public ResponseEntity<?> createAdminForBranch(
            @PathVariable Long branchId,
            @Valid @RequestBody CreateAdminForBranchRequest request) {
        try {
            // Ensure branchId in path matches request
            request.setBranchId(branchId);
            Long adminUserId = platefulAdminService.createAdminForBranch(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("adminUserId", adminUserId, "email", request.getAdminEmail()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage(), "message", e.getMessage()));
        }
    }
}

