package com.Plateful.Plateful.modules.order.domain;

import com.Plateful.Plateful.exception.InvalidOperationException;
import org.springframework.stereotype.Component;

/**
 * Validates allowed lifecycle transitions for orders based on actor role.
 */
@Component
public class OrderStatusTransitionValidator {

    public static final String ROLE_SYSTEM = "SYSTEM";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    /**
     * Validate that the requested transition is allowed for the given actor role.
     */
    public void validate(OrderStatus currentStatus, OrderStatus newStatus, String actorRole) {
        if (currentStatus == null || newStatus == null) {
            throw new InvalidOperationException("Order status cannot be null");
        }
        if (currentStatus == newStatus) {
            return;
        }

        switch (currentStatus) {
            case ORDERED -> {
                if (newStatus == OrderStatus.PREPARING && isKitchen(actorRole)) {
                    return;
                }
                if (newStatus == OrderStatus.CANCELLED && isCustomer(actorRole)) {
                    return;
                }
            }
            case PREPARING -> {
                if (newStatus == OrderStatus.PREPARED_WAITING && isKitchen(actorRole)) {
                    return;
                }
            }
            case PREPARED_WAITING -> {
                if (newStatus == OrderStatus.SERVED && isWaiter(actorRole)) {
                    return;
                }
            }
            case SERVED -> {
                if (newStatus == OrderStatus.COMPLETED && (isAdmin(actorRole) || isSystem(actorRole))) {
                    return;
                }
            }
            default -> {
                // Terminal states: COMPLETED / CANCELLED cannot transition further
            }
        }

        throw new InvalidOperationException(
                "Invalid status transition from " + currentStatus + " to " + newStatus);
    }

    private boolean isKitchen(String role) {
        return "ROLE_KITCHEN".equals(role) || "ROLE_ADMIN".equals(role) || "ROLE_SUPERADMIN".equals(role);
    }

    private boolean isWaiter(String role) {
        return "ROLE_WAITER".equals(role) || "ROLE_ADMIN".equals(role) || "ROLE_SUPERADMIN".equals(role);
    }

    private boolean isAdmin(String role) {
        return "ROLE_ADMIN".equals(role) || "ROLE_SUPERADMIN".equals(role);
    }

    private boolean isCustomer(String role) {
        return ROLE_CUSTOMER.equals(role);
    }

    private boolean isSystem(String role) {
        return ROLE_SYSTEM.equals(role);
    }
}

