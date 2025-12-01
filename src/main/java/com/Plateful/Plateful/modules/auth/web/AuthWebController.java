package com.Plateful.Plateful.modules.auth.web;

import com.Plateful.Plateful.dto.LoginRequest;
import com.Plateful.Plateful.dto.LoginResponse;
import com.Plateful.Plateful.dto.RegisterRequest;
import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.modules.auth.application.AuthApplicationService;
import com.Plateful.Plateful.modules.user.application.UserApplicationService;
import com.Plateful.Plateful.dto.CreateUserRequest;
import com.Plateful.Plateful.service.JwtService;
import com.Plateful.Plateful.util.RequestContext;
import com.Plateful.Plateful.util.TokenBlacklist;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthWebController {

    @Autowired
    private AuthApplicationService authService;

    @Autowired
    private UserApplicationService userService;

    @Autowired
    private JwtService jwtService;

    /**
     * Login endpoint: Multi-tenant architecture - email/password only
     * POST /api/auth/login
     * Request: { "email": "...", "password": "..." }
     * Response: { "token": "<JWT>", "email": "...", "role": "...", "restaurantId":
     * ..., "branchId": ..., "restaurantName": "...", "permissions": [...] }
     * Tenant information (restaurantId, branchId) is inferred from user record
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            // Return full login response with token, email, role, restaurantId, branchId,
            // restaurantName, and permissions
            return ResponseEntity.ok(response);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            // Check if it's a 403 Forbidden (non-admin role trying to log in)
            if (e.getStatusCode() == HttpStatus.FORBIDDEN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", e.getReason(), "message", e.getReason()));
            }
            // Return 401 with message for invalid credentials
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password", "message", "Invalid email or password"));
        } catch (Exception e) {
            // Return 401 for any other error
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password", "message", "Invalid email or password"));
        }
    }

    /**
     * Register endpoint: Multi-tenant architecture
     * POST /api/auth/register
     * Business Rule: Only ROLE_SUPERADMIN and ROLE_ADMIN can register publicly
     * (they need passwords to log in)
     * Request: { "email": "...", "password": "...", "role": "SUPERADMIN" or "ADMIN"
     * (or "ROLE_SUPERADMIN"/"ROLE_ADMIN"), "restaurantId": ... }
     * Response: created user info (without password) or appropriate error
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            // Validate that only admin roles can register publicly
            String role = request.getRole();
            if (role == null || role.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Role is required", "message", "Role is required"));
            }

            // Normalize role to ROLE_ format for internal validation
            String normalizedRole = com.Plateful.Plateful.util.RoleUtils.ensureRolePrefix(role);

            // if (!"ROLE_SUPERADMIN".equals(normalizedRole) &&
            // !"ROLE_ADMIN".equals(normalizedRole)) {
            // return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            // .body(Map.of("error", "Public registration is only allowed for SUPERADMIN or
            // ADMIN",
            // "message", "Public registration is only allowed for SUPERADMIN or ADMIN.
            // Other roles must be created by an admin."));
            // }

            // Convert RegisterRequest to CreateUserRequest
            CreateUserRequest createRequest = new CreateUserRequest();
            createRequest.setPassword(request.getPassword());
            createRequest.setEmail(request.getEmail());
            createRequest.setRole(normalizedRole); // Use normalized role with ROLE_ prefix
            // MULTI-TENANT: restaurantId is required (validated by @NotNull in
            // RegisterRequest)
            createRequest.setRestaurantId(request.getRestaurantId());

            String requesterRole = RequestContext.getRole(); // null for public endpoints
            Long requesterRestId = RequestContext.getRestaurantId(); // null for public endpoints

            UserDTO userDTO = userService.createUser(createRequest, requesterRole, requesterRestId);
            return ResponseEntity.status(HttpStatus.CREATED).body(userDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage(), "message", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Stateless JWT: add token to blacklist if present
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                long expiration = jwtService.extractExpiration(token).getTime();
                TokenBlacklist.add(token, expiration);
            } catch (Exception e) {
                // Invalid token - ignore for logout
            }
        }
        return ResponseEntity.noContent().build();
    }
}
