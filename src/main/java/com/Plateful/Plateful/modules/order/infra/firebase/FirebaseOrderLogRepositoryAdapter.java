package com.Plateful.Plateful.modules.order.infra.firebase;

import com.Plateful.Plateful.entity.OrderLog;
import com.Plateful.Plateful.modules.order.domain.port.OrderLogRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Repository
public class FirebaseOrderLogRepositoryAdapter extends AbstractFirebaseRepository implements OrderLogRepositoryPort {

    @Autowired
    public FirebaseOrderLogRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public List<OrderLog> findByOrderId(Long orderId) {
        final List<OrderLog> logs = new ArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);
        db().child("orderLogs").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                        Object raw = child.getValue();
                        if (raw instanceof Map) {
                            OrderLog log = fromFirebaseMap((Map<?, ?>) raw);
                            if (log != null && log.getOrderId() != null && log.getOrderId().equals(orderId)) {
                                logs.add(log);
                            }
                        }
                    }
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                latch.countDown();
            }
        });
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
        }
        return logs;
    }

    @Override
    public OrderLog save(OrderLog orderLog) {
        if (orderLog.getId() == null) {
            orderLog.setId(newId());
        }
        String key = String.valueOf(orderLog.getId());
        setValue("orderLogs/" + key, toFirebaseMap(orderLog));
        if (orderLog.getOrderId() != null) {
            setValue("orders/" + orderLog.getOrderId() + "/logs/" + key, toFirebaseMap(orderLog));
        }
        return orderLog;
    }

    @Override
    public long count() {
        final long[] count = { 0 };
        final CountDownLatch latch = new CountDownLatch(1);
        db().child("orderLogs").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                count[0] = snapshot.exists() ? snapshot.getChildrenCount() : 0;
                latch.countDown();
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                latch.countDown();
            }
        });
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
        }
        return count[0];
    }

    private Map<String, Object> toFirebaseMap(OrderLog log) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", log.getId());
        m.put("orderId", log.getOrderId());
        m.put("changedBy", log.getChangedBy());
        m.put("previousStatus", log.getPreviousStatus());
        m.put("newStatus", log.getNewStatus());
        m.put("timestamp", log.getTimestamp() != null ? log.getTimestamp().toString() : null);
        m.put("notes", log.getNotes());
        return m;
    }

    private OrderLog fromFirebaseMap(Map<?, ?> map) {
        try {
            OrderLog log = new OrderLog();
            log.setId(asLong(map.get("id")));
            log.setOrderId(asLong(map.get("orderId")));
            log.setChangedBy(asString(map.get("changedBy")));
            log.setPreviousStatus(asString(map.get("previousStatus")));
            log.setNewStatus(asString(map.get("newStatus")));
            log.setTimestamp(parseInstant(asString(map.get("timestamp"))));
            log.setNotes(asString(map.get("notes")));
            return log;
        } catch (Exception e) {
            return null;
        }
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static Long asLong(Object o) {
        if (o == null)
            return null;
        if (o instanceof Number)
            return ((Number) o).longValue();
        try {
            return Long.parseLong(String.valueOf(o));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant parseInstant(String s) {
        if (s == null || s.isEmpty())
            return null;
        try {
            return Instant.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
