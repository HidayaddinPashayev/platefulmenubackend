package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Aggregated summary for top-performing menu items in analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopItemDTO {
    private Long menuItemId;
    private String menuItemName;
    private Long totalQuantity;
    private Long revenueCents;
}


