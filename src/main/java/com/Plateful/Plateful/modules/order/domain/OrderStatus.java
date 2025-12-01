package com.Plateful.Plateful.modules.order.domain;

import java.util.Locale;

/**
 * Enumerates the supported lifecycle states for an order.
 */
public enum OrderStatus {
    ORDERED,
    PREPARING,
    PREPARED_WAITING,
    SERVED,
    COMPLETED,
    CANCELLED;

    public static OrderStatus fromString(String value) {
        if (value == null) {
            return null;
        }
        return OrderStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}

