package com.Plateful.Plateful.modules.dev.service;

import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.dev.dto.DevTokenResponse;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Dev Mode Authentication Service
 * Provides instant JWT token generation for testing without manual login
 * 
 * DEV-ONLY: This service is completely disabled in production via @Profile("dev")
 */
@Service
@Profile("dev")
@RequiredArgsConstructor
public class DevAuthService {

    private static final Logger logger = LoggerFactory.getLogger(DevAuthService.class);

    private final JwtService jwtService;
    private final UserRepositoryPort userRepository;

    /**
     * Generate instant JWT token for a role without authentication
     * 
     * @param role Role to assign (ROLE_SUPERADMIN, ROLE_ADMIN, ROLE_KITCHEN, ROLE_WAITER)
     * @param branchId Optional branch ID (required for ADMIN, KITCHEN, WAITER)
     * @param restaurantId Optional restaurant ID
     * @return JWT token with role and branch/restaurant context
     */
    public DevTokenResponse generateTokenForRole(String role, Long branchId, Long restaurantId) {
        logger.info("Dev Mode: Generating token for role={}, branchId={}, restaurantId={}", role, branchId, restaurantId);

        // Normalize role format
        if (role != null && !role.startsWith("ROLE_")) {
            role = "ROLE_" + role.toUpperCase();
        }

        // Generate email based on role (Multi-tenant: uses email instead of username)
        String email = generateEmailForRole(role, branchId);

        // Try to find existing user with this role
        User user = userRepository.findByEmail(email).orElse(null);

        // If user doesn't exist, create a mock user
        if (user == null) {
            logger.info("Dev Mode: User {} not found, creating mock user", email);
            user = createMockUser(email, role, branchId, restaurantId);
        }

        // Generate permissions based on role
        java.util.List<String> permissions = generatePermissions(user.getRole());

        // Generate token with user context (Multi-tenant: uses email and includes permissions)
        String token = jwtService.generateToken(
            user.getEmail(),
            user.getRole(),
            user.getId(),
            user.getRestaurantId() != null ? user.getRestaurantId() : restaurantId,
            user.getBranchId() != null ? user.getBranchId() : branchId,
            permissions
        );

        logger.info("Dev Mode: Token generated for email={}, role={}", email, role);

        return new DevTokenResponse(
            token,
            email, // Multi-tenant: returns email instead of username
            user.getId(),
            user.getRole(),
            user.getRestaurantId() != null ? user.getRestaurantId() : restaurantId,
            user.getBranchId() != null ? user.getBranchId() : branchId,
            "Dev Mode: Token generated successfully"
        );
    }

    /**
     * Impersonate an existing user by email
     * Multi-tenant architecture: Uses email instead of username
     * 
     * @param email Email to impersonate
     * @return JWT token for the user
     */
    public DevTokenResponse impersonateUser(String email) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        logger.info("Dev Mode: Impersonating user={}", normalizedEmail);

        User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() -> new RuntimeException("User not found: " + normalizedEmail));

        // Generate permissions based on role
        java.util.List<String> permissions = generatePermissions(user.getRole());

        String token = jwtService.generateToken(
            user.getEmail(),
            user.getRole(),
            user.getId(),
            user.getRestaurantId(),
            user.getBranchId(),
            permissions
        );

        logger.info("Dev Mode: Impersonation token generated for email={}, role={}", normalizedEmail, user.getRole());

        return new DevTokenResponse(
            token,
            user.getEmail(),
            user.getId(),
            user.getRole(),
            user.getRestaurantId(),
            user.getBranchId(),
            "Dev Mode: Impersonation token generated successfully"
        );
    }

    /**
     * Switch role for current user (create new token with different role)
     * Multi-tenant architecture: Uses email instead of username
     * 
     * @param currentEmail Current email
     * @param newRole New role to assign
     * @param branchId Optional branch ID for the new role
     * @return New JWT token with updated role
     */
    public DevTokenResponse switchRole(String currentEmail, String newRole, Long branchId) {
        String normalizedCurrentEmail = currentEmail != null ? currentEmail.trim().toLowerCase() : null;
        logger.info("Dev Mode: Switching role for email={} to role={}", normalizedCurrentEmail, newRole);

        // Normalize role format
        if (newRole != null && !newRole.startsWith("ROLE_")) {
            newRole = "ROLE_" + newRole.toUpperCase();
        }

        // Get current user or create mock
        User currentUser = normalizedCurrentEmail != null 
            ? userRepository.findByEmail(normalizedCurrentEmail).orElse(null) 
            : null;
        
        Long restaurantId = currentUser != null ? currentUser.getRestaurantId() : null;

        // Generate new email for the new role
        String newEmail = generateEmailForRole(newRole, branchId);

        // Try to find user with new role
        User newRoleUser = userRepository.findByEmail(newEmail).orElse(null);
        
        if (newRoleUser == null) {
            newRoleUser = createMockUser(newEmail, newRole, branchId, restaurantId);
        }

        // Generate permissions based on role
        java.util.List<String> permissions = generatePermissions(newRole);

        String token = jwtService.generateToken(
            newEmail,
            newRole,
            newRoleUser.getId(),
            newRoleUser.getRestaurantId() != null ? newRoleUser.getRestaurantId() : restaurantId,
            newRoleUser.getBranchId() != null ? newRoleUser.getBranchId() : branchId,
            permissions
        );

        logger.info("Dev Mode: Role switch token generated for email={}, role={}", newEmail, newRole);

        return new DevTokenResponse(
            token,
            newEmail,
            newRoleUser.getId(),
            newRole,
            newRoleUser.getRestaurantId() != null ? newRoleUser.getRestaurantId() : restaurantId,
            newRoleUser.getBranchId() != null ? newRoleUser.getBranchId() : branchId,
            "Dev Mode: Role switch token generated successfully"
        );
    }

    /**
     * Generate email for a role (Multi-tenant: uses email instead of username)
     */
    private String generateEmailForRole(String role, Long branchId) {
        String baseEmail;
        if (Objects.equals(role, "ROLE_SUPERADMIN")) {
            baseEmail = "dev-superadmin@example.com";
        } else if (Objects.equals(role, "ROLE_ADMIN")) {
            baseEmail = "dev-admin" + (branchId != null ? "-branch" + branchId : "") + "@example.com";
        } else if (Objects.equals(role, "ROLE_KITCHEN")) {
            baseEmail = "dev-kitchen" + (branchId != null ? "-branch" + branchId : "") + "@example.com";
        } else if (Objects.equals(role, "ROLE_WAITER")) {
            baseEmail = "dev-waiter" + (branchId != null ? "-branch" + branchId : "") + "@example.com";
        } else {
            baseEmail = "dev-user-" + role.toLowerCase().replace("role_", "") 
                + (branchId != null ? "-branch" + branchId : "") + "@example.com";
        }
        return baseEmail.toLowerCase();
    }

    /**
     * Generate permissions based on role
     */
    private java.util.List<String> generatePermissions(String role) {
        java.util.List<String> permissions = new java.util.ArrayList<>();
        
        if ("ROLE_SUPERADMIN".equals(role)) {
            permissions.add("restaurant:read");
            permissions.add("restaurant:write");
            permissions.add("branch:read");
            permissions.add("branch:write");
            permissions.add("admin:read");
            permissions.add("admin:write");
            permissions.add("staff:read");
            permissions.add("table:read");
        } else if ("ROLE_ADMIN".equals(role)) {
            permissions.add("staff:read");
            permissions.add("staff:write");
            permissions.add("table:read");
            permissions.add("table:write");
            permissions.add("branch:read");
            permissions.add("menu:read");
        }
        
        return permissions;
    }

    /**
     * Create a mock user for testing
     * Multi-tenant architecture: Uses email instead of username
     */
    private User createMockUser(String email, String role, Long branchId, Long restaurantId) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = new User();
        user.setId(System.currentTimeMillis()); // Generate ID
        user.setEmail(normalizedEmail);
        // Only set password for admin roles (ROLE_SUPERADMIN, ROLE_ADMIN)
        if ("ROLE_SUPERADMIN".equals(role) || "ROLE_ADMIN".equals(role)) {
            user.setPasswordHash("$2a$10$devmode"); // Placeholder hash
        } else {
            // Staff (WAITER, KITCHEN) cannot log in, so no password
            user.setPasswordHash(null);
        }
        user.setRole(role);
        user.setRestaurantId(restaurantId != null ? restaurantId : 1L); // Default to 1
        user.setBranchId(branchId);

        // Save mock user
        userRepository.save(user);
        logger.info("Dev Mode: Created mock user email={}, role={}, branchId={}", normalizedEmail, role, branchId);

        return user;
    }
}

