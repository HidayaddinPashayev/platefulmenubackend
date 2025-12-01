package com.Plateful.Plateful.modules.order.infra.firebase;

import com.Plateful.Plateful.util.OrderUpdatePublisher;
import com.Plateful.Plateful.modules.order.domain.OrderUpdateEvent;
import com.google.firebase.database.DatabaseReference;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class FirebaseOrderUpdatePublisherAdapter implements OrderUpdatePublisher {

    @Override
    public void publish(OrderUpdateEvent event) {
        try {
            DatabaseReference database = com.google.firebase.database.FirebaseDatabase.getInstance().getReference();
            if (event == null) {
                return;
            }

            if (event.getOrder() != null) {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("id", event.getOrder().getId());
                orderData.put("restaurantId", event.getOrder().getRestaurantId());
                orderData.put("tableId", event.getOrder().getTableId());
                orderData.put("branchId", event.getOrder().getBranchId());
                orderData.put("guestSessionId", event.getOrder().getGuestSessionId());
                orderData.put("status", event.getOrder().getStatus());
                orderData.put("createdBy", event.getOrder().getCreatedBy());
                orderData.put("totalCents", event.getOrder().getTotalCents());
                orderData.put("createdAt",
                        event.getOrder().getCreatedAt() != null ? event.getOrder().getCreatedAt().toString() : null);
                orderData.put("updatedAt",
                        event.getOrder().getUpdatedAt() != null ? event.getOrder().getUpdatedAt().toString() : null);
                orderData.put("version", event.getOrder().getVersion());

                String orderIdKey = String.valueOf(event.getOrder().getId());
                if (event.getRestaurantId() != null) {
                    String path = String.format("restaurants/%d/orders/%s", event.getRestaurantId(), orderIdKey);
                    database.child(path).setValueAsync(orderData);
                }
                database.child("orders").child(orderIdKey).setValueAsync(orderData);
            }

            Map<String, Object> updatePayload = new HashMap<>();
            updatePayload.put("orderId", event.getOrderId());
            updatePayload.put("previousStatus",
                    event.getPreviousStatus() != null ? event.getPreviousStatus().name() : null);
            updatePayload.put("status", event.getNewStatus() != null ? event.getNewStatus().name() : null);
            updatePayload.put("restaurantId", event.getRestaurantId());
            updatePayload.put("branchId", event.getBranchId());
            updatePayload.put("tableId", event.getTableId());
            updatePayload.put("guestSessionId", event.getGuestSessionId());
            updatePayload.put("changedBy", event.getChangedBy());
            updatePayload.put("changedByRole", event.getChangedByRole());
            updatePayload.put("timestamp", event.getTimestamp() != null ? event.getTimestamp().toString() : null);

            database.child("order_updates").child(String.valueOf(event.getOrderId())).setValueAsync(updatePayload);
        } catch (Exception e) {
            System.err.println("Error pushing to Firebase: " + e.getMessage());
        }
    }
}
