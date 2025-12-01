package com.Plateful.Plateful.modules.superadmin.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record FinancialReportRequest(
                @NotNull Long restaurantId,
                Long branchId,
                @NotNull Instant startDate,
                @NotNull Instant endDate,
                @NotNull FinancialInterval interval) {
}
