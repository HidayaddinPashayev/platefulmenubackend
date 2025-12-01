package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model representing a managed user (branch manager or POS staff).
 * Multi-tenant architecture: Uses email instead of username
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminUserResponse {
    private Long userId;
    private String email; // Multi-tenant: Changed from username to email
    private String role;
    private Long restaurantId;
    private Long branchId;
}


