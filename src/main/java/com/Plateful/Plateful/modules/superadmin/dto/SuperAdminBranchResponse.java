package com.Plateful.Plateful.modules.superadmin.dto;

import java.time.Instant;

/**
 * Immutable payload returned by the Superadmin dashboard when describing a
 * branch.
 */
public record SuperAdminBranchResponse(
                Long branchId,
                String branchName,
                Long restaurantId,
                String restaurantName,
                Long managerUserId,
                String managerUsername,
                String managerRole,
                Long openOrders,
                Long todaysRevenueCents,
                Integer activeSessionCount,
                Instant lastOrderAt) {
}
