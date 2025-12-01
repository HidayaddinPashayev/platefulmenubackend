package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating menu items.
 * Only ROLE_ADMIN and ROLE_SUPERADMIN can create menu items.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMenuItemRequest {
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Price in cents is required")
    @Positive(message = "Price must be positive")
    private Long priceCents;
    
    private String category;
    
    private Boolean isAvailable = true;
}

