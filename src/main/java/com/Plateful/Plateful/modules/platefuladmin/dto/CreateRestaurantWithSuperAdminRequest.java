package com.Plateful.Plateful.modules.platefuladmin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a restaurant with a superadmin user
 * Used by Plateful internal admin panel
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestaurantWithSuperAdminRequest {

    @NotBlank(message = "Restaurant name is required")
    private String restaurantName;

    @NotBlank(message = "Superadmin email is required")
    @Email(message = "Invalid email format")
    private String superadminEmail;

    @NotBlank(message = "Superadmin password is required")
    private String superadminPassword;

    private String timezone;
    private String currency;
    private String settingsJson;
}

