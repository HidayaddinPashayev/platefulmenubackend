package com.Plateful.Plateful.modules.superadmin.dto;

import java.util.List;

public record FinancialReportResponse(
        Long restaurantId,
        Long branchId,
        FinancialInterval interval,
        long totalRevenueCents,
        long averageOrderValueCents,
        long orderCount,
        String currency,
        List<RevenueDataPoint> revenue,
        List<TopMenuItemDTO> topItems) {
}
