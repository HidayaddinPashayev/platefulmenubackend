package com.Plateful.Plateful.modules.dev.web;

import com.Plateful.Plateful.modules.dev.dto.DevTokenResponse;
import com.Plateful.Plateful.modules.dev.service.DevAuthService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Dev Mode Authentication Controller
 * Provides instant JWT token generation for testing without manual login
 * 
 * DEV-ONLY: This controller is completely disabled in production via @Profile("dev")
 * 
 * Security: Only accessible in dev profile. Consider adding IP whitelist or X-Dev-Mode-Key header check.
 */
@RestController
@RequestMapping("/dev/auth")
@Profile("dev")
@RequiredArgsConstructor
public class DevAuthController {

    private static final Logger logger = LoggerFactory.getLogger(DevAuthController.class);

    private final DevAuthService devAuthService;

    /**
     * Generate instant JWT token for a role
     * 
     * GET /dev/auth/token?role=ADMIN&branchId=1&restaurantId=1
     * 
     * @param role Role to assign (SUPERADMIN, ADMIN, KITCHEN, WAITER)
     * @param branchId Optional branch ID (required for ADMIN, KITCHEN, WAITER)
     * @param restaurantId Optional restaurant ID
     * @return JWT token with role and branch/restaurant context
     */
    @GetMapping("/token")
    public ResponseEntity<DevTokenResponse> generateToken(
            @RequestParam String role,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long restaurantId) {
        
        logger.info("Dev Mode: Token request - role={}, branchId={}, restaurantId={}", role, branchId, restaurantId);
        
        DevTokenResponse response = devAuthService.generateTokenForRole(role, branchId, restaurantId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Impersonate an existing user by email
     * Multi-tenant architecture: Uses email instead of username
     * 
     * GET /dev/auth/impersonate?email=admin@example.com
     * 
     * @param email Email to impersonate
     * @return JWT token for the user
     */
    @GetMapping("/impersonate")
    public ResponseEntity<DevTokenResponse> impersonateUser(@RequestParam String email) {
        logger.info("Dev Mode: Impersonation request - email={}", email);
        
        DevTokenResponse response = devAuthService.impersonateUser(email);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Switch role for current user (create new token with different role)
     * Multi-tenant architecture: Uses email instead of username
     * 
     * GET /dev/auth/switch-role?currentEmail=admin@example.com&newRole=KITCHEN&branchId=1
     * 
     * @param currentEmail Current email
     * @param newRole New role to assign
     * @param branchId Optional branch ID for the new role
     * @return New JWT token with updated role
     */
    @GetMapping("/switch-role")
    public ResponseEntity<DevTokenResponse> switchRole(
            @RequestParam String currentEmail,
            @RequestParam String newRole,
            @RequestParam(required = false) Long branchId) {
        
        logger.info("Dev Mode: Role switch request - email={}, newRole={}, branchId={}", 
            currentEmail, newRole, branchId);
        
        DevTokenResponse response = devAuthService.switchRole(currentEmail, newRole, branchId);
        
        return ResponseEntity.ok(response);
    }
}

