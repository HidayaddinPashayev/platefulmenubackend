package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MenuItem model stored in Firebase.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {

    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
    private Long priceCents;
    private String category;
    private Boolean isAvailable = true;
}

