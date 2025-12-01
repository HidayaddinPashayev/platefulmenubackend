package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRestaurantRequest {
    private Long id; // Optional - will be generated if not provided
    
    @NotBlank
    private String name;
    
    @NotNull
    private Long ownerSuperAdminId; // The SUPERADMIN user who owns this restaurant
    
    private String timezone;
    
    private String currency;
    
    private String settingsJson;
}

