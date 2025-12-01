package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration request.
 * Business Rules:
 * - Only SUPERADMIN and ADMIN can register (they need passwords)
 * - Public registration is restricted to admin roles only
 * - Role can be provided with or without ROLE_ prefix (e.g., "SUPERADMIN" or "ROLE_SUPERADMIN")
 * - MULTI-TENANT: restaurantId is required
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Role is required")
    private String role; // "SUPERADMIN" or "ADMIN" (or "ROLE_SUPERADMIN"/"ROLE_ADMIN")

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId; // MULTI-TENANT: Required for multi-tenant architecture
}

