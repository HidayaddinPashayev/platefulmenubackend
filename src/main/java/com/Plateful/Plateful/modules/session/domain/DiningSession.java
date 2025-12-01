package com.Plateful.Plateful.modules.session.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiningSession {
    private String id;
    private Long restaurantId;
    private Long branchId;
    private Long tableId;
    private String sessionOwnerId;
    private boolean active = true;
    private Instant openedAt;
    private Instant closedAt;
    private String closedBy;
}
