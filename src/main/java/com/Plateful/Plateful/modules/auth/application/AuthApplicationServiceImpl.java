package com.Plateful.Plateful.modules.auth.application;

import com.Plateful.Plateful.dto.LoginRequest;
import com.Plateful.Plateful.dto.LoginResponse;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.auth.domain.port.PasswordHasherPort;
import com.Plateful.Plateful.modules.auth.domain.port.TokenIssuerPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

/**
 * Authentication service - Multi-tenant architecture
 * Login uses ONLY email/password - tenant information is inferred from user record
 */
@Service
public class AuthApplicationServiceImpl implements AuthApplicationService {

    @Autowired
    private UserRepositoryPort userRepository;

    @Autowired
    private PasswordHasherPort passwordHasher;

    @Autowired
    private TokenIssuerPort tokenIssuer;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        String inputEmail = loginRequest.getEmail() != null ? loginRequest.getEmail().trim().toLowerCase() : "";
        String inputPassword = loginRequest.getPassword() != null ? loginRequest.getPassword() : "";

        if (inputEmail.isEmpty() || inputPassword.isEmpty()) {
            System.out.println("Login failed: Empty email or password");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        System.out.println("Attempting login for email: " + inputEmail);

        // Find user by email
        User user = userRepository.findByEmail(inputEmail)
                .orElseThrow(() -> {
                    System.out.println("Login failed: User not found for email: " + inputEmail);
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
                });

        System.out.println("User found: email=" + user.getEmail() + ", role=" + user.getRole() + 
                ", restaurantId=" + user.getRestaurantId() + ", branchId=" + user.getBranchId());

        // BUSINESS RULE: Only ROLE_SUPERADMIN and ROLE_ADMIN can log in
        String role = user.getRole();
        boolean isAdminRole = "ROLE_SUPERADMIN".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isAdminRole) {
            System.out.println("Login failed: User role '" + role + "' cannot log in");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                "This user type cannot log in. Only ROLE_SUPERADMIN and ROLE_ADMIN can authenticate.");
        }

        // MULTI-TENANT VALIDATION: SUPERADMIN and ADMIN must have restaurantId
        if (user.getRestaurantId() == null) {
            System.out.println("Login failed: User missing restaurantId");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, 
                "User account is not configured for login. Restaurant assignment required.");
        }

        // MULTI-TENANT VALIDATION: ADMIN must have branchId
        if ("ROLE_ADMIN".equals(role) && user.getBranchId() == null) {
            System.out.println("Login failed: ADMIN user missing branchId");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, 
                "User account is not configured for login. Branch assignment required for ADMIN.");
        }

        // Verify user has a password (should always be true for admin roles, but check anyway)
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            System.out.println("Login failed: User has no password hash");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, 
                "User account is not configured for login. Please contact an administrator.");
        }

        // Verify password
        String stored = user.getPasswordHash();
        boolean passwordMatches = passwordHasher.matches(inputPassword, stored);
        System.out.println("Password verification: " + (passwordMatches ? "SUCCESS" : "FAILED"));
        
        if (!passwordMatches) {
            System.out.println("Login failed: Password mismatch for email: " + inputEmail);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Generate permissions based on role
        List<String> permissions = generatePermissions(role);

        // Generate JWT token with tenant information
        String token = tokenIssuer.generateToken(
                user.getEmail(),
                user.getRole(),
                user.getId(),
                user.getRestaurantId(),
                user.getBranchId(),
                permissions);
        
        // Fetch restaurant name
        String restaurantName = null;
        if (user.getRestaurantId() != null) {
            restaurantName = restaurantRepository.findById(user.getRestaurantId())
                    .map(Restaurant::getName)
                    .orElse(null);
        }
        
        System.out.println("User logged in successfully: " + user.getEmail() + " with role: " + user.getRole() + 
                ", restaurantId: " + user.getRestaurantId() + ", branchId: " + user.getBranchId());
        
        return new LoginResponse(
                token,
                user.getEmail(),
                user.getId(),
                user.getRole(),
                user.getRestaurantId(),
                user.getBranchId(),
                restaurantName,
                permissions);
    }

    /**
     * Generate permissions based on role
     */
    private List<String> generatePermissions(String role) {
        List<String> permissions = new ArrayList<>();
        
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
}
