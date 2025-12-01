package com.Plateful.Plateful.modules.superadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating a manager or POS staff account from the dashboard.
 */
public record SuperAdminManagerRequest(
        @NotBlank @Size(min = 3, max = 64) String username,
        @NotBlank @Size(min = 8, max = 128) String password,
        @NotNull Long restaurantId,
        @NotNull Long branchId,
        @NotBlank String role) {
}
