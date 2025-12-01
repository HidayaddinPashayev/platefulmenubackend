package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating menu items.
 * Only ROLE_ADMIN and ROLE_SUPERADMIN can update menu items.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMenuItemRequest {
    private String name;
    private String description;
    
    @Positive(message = "Price must be positive")
    private Long priceCents;
    
    private String category;
    private Boolean isAvailable;
}

