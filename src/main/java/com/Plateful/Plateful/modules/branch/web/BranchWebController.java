package com.Plateful.Plateful.modules.branch.web;

import com.Plateful.Plateful.dto.BranchDTO;
import com.Plateful.Plateful.dto.CreateBranchRequest;
import com.Plateful.Plateful.dto.UpdateBranchRequest;
import com.Plateful.Plateful.modules.branch.application.BranchApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BranchWebController {

    @Autowired
    private BranchApplicationService branchService;

    @PostMapping("/restaurants/{restaurantId}/branches")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<BranchDTO> create(@PathVariable Long restaurantId,
            @Valid @RequestBody CreateBranchRequest request) {
        request.setRestaurantId(restaurantId); // Ensure restaurantId matches path
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(branchService.createBranch(request, role, restId));
    }

    @GetMapping("/branches/{branchId}")
    public ResponseEntity<BranchDTO> get(@PathVariable Long branchId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(branchService.getBranch(branchId, role, restId));
    }

    @GetMapping("/restaurants/{restaurantId}/branches")
    public ResponseEntity<List<BranchDTO>> listByRestaurant(@PathVariable Long restaurantId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(branchService.listBranches(restaurantId, role, restId));
    }

    @PutMapping("/branches/{branchId}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<BranchDTO> update(@PathVariable Long branchId, @RequestBody UpdateBranchRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(branchService.updateBranch(branchId, request, role, restId));
    }

    @DeleteMapping("/branches/{branchId}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long branchId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        branchService.deleteBranch(branchId, role, restId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/branches/{branchId}/assign-admin")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> assignAdmin(@PathVariable Long branchId, @RequestBody Map<String, Long> request) {
        Long adminUserId = request.get("adminUserId");
        if (adminUserId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "missing_admin_user_id",
                            "message", "Admin User ID is required"));
        }
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        try {
            BranchDTO result = branchService.assignAdmin(branchId, adminUserId, role, restId);
            // Return success response with proper structure
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Admin assigned to branch successfully",
                    "branchId", result.getId() != null ? result.getId() : branchId,
                    "adminId", result.getAdminUserId() != null ? result.getAdminUserId() : adminUserId));
        } catch (com.Plateful.Plateful.exception.BadRequestException e) {
            // Handle branch already has admin error
            if (e.getMessage() != null && e.getMessage().contains("already has an assigned admin")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "branch_has_admin",
                                "message", e.getMessage()));
            }
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "bad_request", "message", e.getMessage()));
        } catch (com.Plateful.Plateful.exception.ResourceNotFoundException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "not_found", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "internal_error", "message", "An unexpected error occurred"));
        }
    }

    /**
     * Unassign admin from branch
     * DELETE /api/branches/{branchId}/unassign-admin
     * Allows superadmin to remove admin assignment from a branch
     */
    @DeleteMapping("/branches/{branchId}/unassign-admin")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> unassignAdmin(@PathVariable Long branchId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        try {
            BranchDTO result = branchService.unassignAdmin(branchId, role, restId);
            // Return success response with proper structure
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Admin unassigned from branch successfully",
                    "branchId", result.getId() != null ? result.getId() : branchId,
                    "adminId", result.getAdminUserId() != null ? result.getAdminUserId() : null));
        } catch (com.Plateful.Plateful.exception.BadRequestException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "bad_request", "message", e.getMessage()));
        } catch (com.Plateful.Plateful.exception.ResourceNotFoundException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "not_found", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "internal_error", "message", "An unexpected error occurred"));
        }
    }
}
