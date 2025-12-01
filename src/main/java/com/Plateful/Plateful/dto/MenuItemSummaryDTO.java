package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemSummaryDTO {
    private Long menuItemId;
    private Long restaurantId;
    private String name;
    private String description;
    private Long priceCents;
    private Double price;
    private String category;
    private Boolean available;
}

