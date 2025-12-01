package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Optional model for inventory management.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    private Long id;
    private Long restaurantId;
    private String itemName;
    private Integer qty;
}

