package com.Plateful.Plateful.modules.superadmin.dto;

import jakarta.validation.constraints.Size;

/**
 * Partial update payload for manager/staff accounts.
 */
public record SuperAdminManagerUpdateRequest(
        @Size(min = 8, max = 128) String password,
        Long restaurantId,
        Long branchId,
        String role) {
}
