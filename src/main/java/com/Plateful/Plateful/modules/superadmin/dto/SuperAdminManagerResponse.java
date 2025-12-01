package com.Plateful.Plateful.modules.superadmin.dto;

/**
 * Lightweight user projection shown to the dashboard UI.
 */
public record SuperAdminManagerResponse(
        Long userId,
        String username,
        String role,
        Long restaurantId,
        Long branchId) {
}
