package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Aggregated analytics response for the Superadmin dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialAnalyticsResponse {
    private Long restaurantId;
    private Long branchId;
    private RevenueBreakdownDTO daily;
    private RevenueBreakdownDTO weekly;
    private RevenueBreakdownDTO monthly;
    private List<TopItemDTO> topItems;
}


