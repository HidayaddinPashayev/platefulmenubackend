package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Request payload describing the analytics scope and optional custom date
 * range.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialAnalyticsRequest {

    private Long restaurantId;

    private Long branchId;

    /**
     * Optional custom range start (inclusive). When omitted, the default window
     * depends on the granularity.
     */
    private Instant fromDate;

    /**
     * Optional custom range end (inclusive). When omitted, the default window
     * depends on the granularity.
     */
    private Instant toDate;

    @NotNull(message = "Granularity is required")
    private AnalyticsGranularity granularity;

    public enum AnalyticsGranularity {
        DAILY,
        WEEKLY,
        MONTHLY
    }
}
