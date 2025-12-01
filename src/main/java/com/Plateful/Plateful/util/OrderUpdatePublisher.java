package com.Plateful.Plateful.util;

import com.Plateful.Plateful.modules.order.domain.OrderUpdateEvent;

/**
 * Port interface to publish order updates to external systems.
 * Domain layer depends on this interface, not on concrete infrastructure.
 */
public interface OrderUpdatePublisher {

    void publish(OrderUpdateEvent event);
}
