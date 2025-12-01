package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating or updating branches through the Superadmin dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminBranchRequest {

    @NotBlank(message = "Branch name is required")
    private String name;

    @NotNull(message = "Restaurant ID is required")
    @Min(value = 1, message = "Restaurant ID must be positive")
    private Long restaurantId;

    /**
     * Optional identifier of the manager assigned to the branch.
     */
    private Long managerUserId;
}


