package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for menu item representation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDTO {

    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
    private Long priceCents;
    private String category;
    private Boolean isAvailable;
}

