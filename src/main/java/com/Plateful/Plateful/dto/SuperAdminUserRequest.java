package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating users (branch managers or POS staff) from the Superadmin dashboard.
 * Multi-tenant architecture: Uses email instead of username
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminUserRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email; // Multi-tenant: Changed from username to email

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Role is required")
    private String role; // Expected values: BRANCH_MANAGER or POS_STAFF, resolved server-side

    @NotNull(message = "Restaurant ID is required")
    @Min(value = 1, message = "Restaurant ID must be positive")
    private Long restaurantId;

    /**
     * Branch association is optional at creation time; SuperAdmin can link later.
     */
    private Long branchId;
}


