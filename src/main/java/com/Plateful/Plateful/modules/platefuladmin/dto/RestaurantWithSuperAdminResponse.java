package com.Plateful.Plateful.modules.platefuladmin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for restaurant with superadmin creation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantWithSuperAdminResponse {

    private Long restaurantId;
    private String restaurantName;
    private Long superadminUserId;
    private String superadminEmail;
}

