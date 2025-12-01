package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents aggregated revenue figures for a given time slice.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueBreakdownDTO {
    private Long revenueCents;
    private Long ordersCount;
}


