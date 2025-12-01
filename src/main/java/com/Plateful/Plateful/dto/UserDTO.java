package com.Plateful.Plateful.dto;

import com.Plateful.Plateful.entity.SalaryPeriod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User DTO - Multi-tenant architecture
 * Uses email instead of username
 * Includes staff-specific fields for staff members
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email; // Changed from username to email
    private String role;
    private Long restaurantId; // Mandatory for SUPERADMIN and ADMIN
    private Long branchId; // Mandatory for ADMIN, null for SUPERADMIN

    private String fullName;
    private String firstName;
    private String lastName;

    // Staff-specific fields (populated for staff members: ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.)
    private String phoneNumber;
    /**
     * Convenience alias for legacy consumers that expect `phone`.
     */
    private String phone;
    private Double salaryAmount;
    private SalaryPeriod salaryPeriod;
}


