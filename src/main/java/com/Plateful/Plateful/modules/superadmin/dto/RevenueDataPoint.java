package com.Plateful.Plateful.modules.superadmin.dto;

public record RevenueDataPoint(
        String label,
        long revenueCents,
        long orderCount) {
}
