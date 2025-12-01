package com.Plateful.Plateful.dto;

import com.Plateful.Plateful.entity.SalaryPeriod;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * DTO for creating users - Multi-tenant architecture
 * Business Rules:
 * - ROLE_SUPERADMIN and ROLE_ADMIN: password REQUIRED
 * - All other roles (ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.): password MUST be null/not provided (STAFF cannot log in)
 * - SUPERADMIN: restaurantId REQUIRED (enforces 1-to-1 relationship)
 * - ADMIN: restaurantId and branchId REQUIRED
 * - STAFF: restaurantId, branchId, phoneNumber, salaryAmount, salaryPeriod REQUIRED
 */
@Data
public class CreateUserRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email; // Changed from username to email
    
    /**
     * Password is REQUIRED only for ROLE_SUPERADMIN and ROLE_ADMIN.
     * For all other roles, password must be null or not provided.
     */

    private String password;
    
    @NotBlank(message = "Role is required")
    private String role; // ROLE_SUPERADMIN, ROLE_ADMIN, ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.
    
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId; // Mandatory for all roles
    
    private Long branchId; // Required for ADMIN, WAITER, and KITCHEN roles (null for SUPERADMIN)

    // Profile fields
    private String fullName;
    private String firstName;
    private String lastName;
    
    // Staff-specific fields (required for staff roles: ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.)
    private String phoneNumber; // Required for staff members
    
    @Positive(message = "Salary amount must be greater than 0")
    private Double salaryAmount; // Required for staff members
    
    private SalaryPeriod salaryPeriod; // Required for staff members: DAILY, WEEKLY, or MONTHLY
}
