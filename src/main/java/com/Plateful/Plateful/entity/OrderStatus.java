package com.Plateful.Plateful.entity;

/**
 * Order status enum representing the lifecycle of an order.
 * ORDERED -> PREPARING -> PREPARED_WAITING -> SERVED -> COMPLETED
 */
public enum OrderStatus {
    ORDERED,           // Order created, customer can still modify
    PREPARING,         // Kitchen accepted order, customer locked out
    PREPARED_WAITING,  // Kitchen finished, waiting for waiter
    SERVED,            // Waiter delivered meal
    COMPLETED          // Payment confirmed, session closed
}

