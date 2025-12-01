package com.Plateful.Plateful.modules.superadmin.dto;

import java.time.Instant;

public record PosSessionView(
                String sessionId,
                Long restaurantId,
                Long branchId,
                Long tableId,
                String tableName,
                String sessionOwnerId,
                boolean active,
                Instant openedAt,
                long openOrderCount,
                long openOrderValueCents,
                boolean overrideAllowed) {
}
