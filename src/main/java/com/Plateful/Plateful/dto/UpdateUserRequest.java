package com.Plateful.Plateful.dto;

import com.Plateful.Plateful.entity.SalaryPeriod;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * DTO for updating users.
 * Business Rules:
 * - Password can only be updated for ROLE_SUPERADMIN and ROLE_ADMIN
 * - Non-admin roles cannot have passwords set or updated
 * - Staff fields (phoneNumber, salaryAmount, salaryPeriod) can be updated for staff members
 */
@Data
public class UpdateUserRequest {
    /**
     * Password can only be set/updated for ROLE_SUPERADMIN and ROLE_ADMIN.
     * For other roles, this field is ignored or must be null.
     */
    private String password;
    
    private String role; // optional (restricted by requester role)
    private Long restaurantId; // optional (restricted by role)
    private Long branchId; // optional (restricted by role)
    
    private String fullName; // optional
    private String firstName; // optional
    private String lastName; // optional

    // Staff-specific fields (can be updated for staff members)
    private String phoneNumber; // Can be updated for staff members
    
    @Positive(message = "Salary amount must be greater than 0")
    private Double salaryAmount; // Can be updated for staff members
    
    private SalaryPeriod salaryPeriod; // Can be updated for staff members: DAILY, WEEKLY, or MONTHLY
}


