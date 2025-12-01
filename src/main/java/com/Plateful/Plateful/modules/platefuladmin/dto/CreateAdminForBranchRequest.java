package com.Plateful.Plateful.modules.platefuladmin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating an admin user for a branch
 * Used by Plateful internal admin panel
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAdminForBranchRequest {

    @NotBlank(message = "Admin email is required")
    @Email(message = "Invalid email format")
    private String adminEmail;

    @NotBlank(message = "Admin password is required")
    private String adminPassword;

    @NotNull(message = "Branch ID is required")
    private Long branchId;
}

