package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for the Superadmin branch management endpoints.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminBranchResponse {
    private Long id;
    private String name;
    private Long restaurantId;
    private Long managerUserId;
    private String managerUsername;
    private String managerEmail;
}


