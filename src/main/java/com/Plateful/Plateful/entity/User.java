package com.Plateful.Plateful.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User model stored in Firebase.
 * Multi-tenant architecture: email is used as the key.
 * - SUPERADMIN: Must have exactly one restaurantId, cannot change it after creation
 * - ADMIN: Must have exactly one restaurantId and one branchId
 * - STAFF (ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.): No login, stored as data only, tied to branch
 *   Staff members have additional fields: phoneNumber, salaryAmount, salaryPeriod
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String email; // Email is used as the key in Firebase for login
    @JsonAlias("password") // accept legacy Firebase field name
    private String passwordHash;
    private String role; // ROLE_SUPERADMIN, ROLE_ADMIN, ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.
    private Long restaurantId; // Mandatory for SUPERADMIN and ADMIN, must match exactly one restaurant
    private Long branchId; // Mandatory for ADMIN, optional for SUPERADMIN (can be null)

    // Staff profile fields
    private String fullName;
    private String firstName;
    private String lastName;
    private String phoneNumber; // Required for staff members
    private Double salaryAmount; // Required for staff members, stored for financial reporting
    private SalaryPeriod salaryPeriod; // Required for staff members: DAILY, WEEKLY, or MONTHLY
}

