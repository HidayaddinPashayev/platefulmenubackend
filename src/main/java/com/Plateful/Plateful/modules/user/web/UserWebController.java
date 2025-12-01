package com.Plateful.Plateful.modules.user.web;

import com.Plateful.Plateful.dto.CreateUserRequest;
import com.Plateful.Plateful.dto.UpdateUserRequest;
import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.modules.user.application.UserApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserWebController {

    @Autowired
    private UserApplicationService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPERADMIN', 'ADMIN')")
    public ResponseEntity<UserDTO> create(@Valid @RequestBody CreateUserRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.createUser(request, role, restId));
    }

    /**
     * Get user by email (Multi-tenant: email URL encoded in path)
     * GET /api/users/{email}
     */
    @GetMapping("/{email:.+}")
    public ResponseEntity<UserDTO> get(@PathVariable String email) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        // Decode email if URL encoded
        String decodedEmail = java.net.URLDecoder.decode(email, java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok(userService.getUser(decodedEmail, role, restId));
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> list() {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.listUsers(role, restId));
    }

    /**
     * Update user by email (Multi-tenant: email URL encoded in path)
     * PATCH /api/users/{email}
     */
    @PatchMapping("/{email:.+}")
    public ResponseEntity<UserDTO> update(@PathVariable String email, @Valid @RequestBody UpdateUserRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        // Decode email if URL encoded
        String decodedEmail = java.net.URLDecoder.decode(email, java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok(userService.updateUser(decodedEmail, request, role, restId));
    }

    /**
     * Delete user by email (Multi-tenant: email URL encoded in path)
     * DELETE /api/users/{email}
     */
    @DeleteMapping("/{email:.+}")
    public ResponseEntity<Void> delete(@PathVariable String email) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        // Decode email if URL encoded
        String decodedEmail = java.net.URLDecoder.decode(email, java.nio.charset.StandardCharsets.UTF_8);
        userService.deleteUser(decodedEmail, role, restId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser() {
        // Multi-tenant: SecurityContext stores email as username
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return ResponseEntity.ok(userService.getCurrentUser(email));
    }

    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateCurrentUser(@RequestBody UpdateUserRequest request) {
        // Multi-tenant: SecurityContext stores email as username
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return ResponseEntity.ok(userService.updateCurrentUser(email, request));
    }

    @GetMapping("/branches/{branchId}/waiters")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERADMIN') and @security.branchPermission(#branchId)")
    public ResponseEntity<List<UserDTO>> listWaitersByBranch(@PathVariable Long branchId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.listWaitersByBranch(branchId, role, restId));
    }
}
