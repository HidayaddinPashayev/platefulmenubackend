package com.Plateful.Plateful.modules.session.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionSummary {
    private String sessionId;
    private Long restaurantId;
    private Long branchId;
    private Long tableId;
    private Instant closedAt;
    private String closedBy;
    private int totalOrders;
    private long totalAmountCents;
    private List<Long> orderIds;
}
