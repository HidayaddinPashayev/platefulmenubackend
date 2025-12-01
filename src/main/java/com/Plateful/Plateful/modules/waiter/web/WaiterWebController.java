package com.Plateful.Plateful.modules.waiter.web;

import com.Plateful.Plateful.dto.CreateUserRequest;
import com.Plateful.Plateful.dto.UpdateUserRequest;
import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.modules.user.application.UserApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Waiter management endpoints for ADMIN role.
 * ADMIN can create/update/delete WAITERS only in their own branch.
 */
@RestController
@RequestMapping("/api")
public class WaiterWebController {

    @Autowired
    private UserApplicationService userService;

    @PostMapping("/branches/{branchId}/waiters")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN') and @security.branchPermission(#branchId)")
    public ResponseEntity<UserDTO> createWaiter(@PathVariable Long branchId, @Valid @RequestBody CreateUserRequest request) {
        // Ensure the waiter is created for this branch
        request.setBranchId(branchId);
        request.setRole("ROLE_WAITER"); // Force role to WAITER
        
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(request, role, restId));
    }

    @GetMapping("/branches/{branchId}/waiters")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN') and @security.branchPermission(#branchId)")
    public ResponseEntity<List<UserDTO>> listWaiters(@PathVariable Long branchId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.listWaitersByBranch(branchId, role, restId));
    }

    @PutMapping("/waiters/{waiterId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public ResponseEntity<UserDTO> updateWaiter(@PathVariable String waiterId, @RequestBody UpdateUserRequest request) {
        // waiterId is actually username
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.updateUser(waiterId, request, role, restId));
    }

    @DeleteMapping("/waiters/{waiterId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN')")
    public ResponseEntity<Void> deleteWaiter(@PathVariable String waiterId) {
        // waiterId is actually username
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        userService.deleteUser(waiterId, role, restId);
        return ResponseEntity.noContent().build();
    }
}

