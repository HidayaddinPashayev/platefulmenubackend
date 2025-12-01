package com.Plateful.Plateful.modules.order.infra.firebase;

import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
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
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Repository
public class FirebaseOrderRepositoryAdapter extends AbstractFirebaseRepository implements OrderRepositoryPort {

    @Autowired
    public FirebaseOrderRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<Order> findById(Long id) {
		return getOrderAtPath("orders/" + id);
    }

    @Override
    public Optional<Order> findByIdAndBranchId(Long id, Long branchId) {
        if (id == null || branchId == null) {
            return Optional.empty();
        }
        return findById(id).filter(order -> Objects.equals(order.getBranchId(), branchId));
    }

    @Override
    public Optional<Order> findByIdAndGuestSessionId(Long id, String guestSessionId) {
        Optional<Order> o = findById(id);
        return o.filter(order -> Objects.equals(order.getGuestSessionId(), guestSessionId));
    }

    @Override
    public List<Order> findByRestaurantId(Long restaurantId) {
		final List<Order> list = new ArrayList<>();
		final CountDownLatch latch = new CountDownLatch(1);
		db().child("restaurants").child(String.valueOf(restaurantId)).child("orders")
				.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
					@Override
					public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
						if (snapshot.exists()) {
							for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
								Object raw = child.getValue();
								if (raw instanceof Map) {
									Order o = fromFirebaseMap((Map<?, ?>) raw);
									if (o != null) list.add(o);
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
		} catch (InterruptedException ignored) {}
		return list;
    }

    @Override
    public List<Order> findByGuestSessionId(String guestSessionId) {
        final List<Order> out = new ArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);
        db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                        Object raw = child.getValue();
                        if (raw instanceof Map) {
                            Order o = fromFirebaseMap((Map<?, ?>) raw);
                            if (o != null && Objects.equals(o.getGuestSessionId(), guestSessionId)) {
                                out.add(o);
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
        } catch (InterruptedException ignored) {}
        return out;
    }

    @Override
    public List<Order> findByBranchId(Long branchId) {
        final List<Order> out = new ArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);
        db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                        Object raw = child.getValue();
                        if (raw instanceof Map) {
                            Order o = fromFirebaseMap((Map<?, ?>) raw);
                            if (o != null && Objects.equals(o.getBranchId(), branchId)) {
                                out.add(o);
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
        } catch (InterruptedException ignored) {}
        return out;
    }

    @Override
    public List<Order> findBySessionId(String sessionId) {
		final List<Order> out = new ArrayList<>();
		final CountDownLatch latch = new CountDownLatch(1);
		db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
			@Override
			public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
				if (snapshot.exists()) {
					for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
						Object raw = child.getValue();
						if (raw instanceof Map) {
							Order o = fromFirebaseMap((Map<?, ?>) raw);
							if (o != null && Objects.equals(o.getGuestSessionId(), sessionId)) {
								out.add(o);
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
		} catch (InterruptedException ignored) {}
		return out;
    }

    @Override
    public List<Order> findByBranchIdAndStatus(Long branchId, String status) {
		final List<Order> out = new ArrayList<>();
		final CountDownLatch latch = new CountDownLatch(1);
		db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
			@Override
			public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
				if (snapshot.exists()) {
					for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
						Object raw = child.getValue();
						if (raw instanceof Map) {
							Order o = fromFirebaseMap((Map<?, ?>) raw);
							if (o != null 
								&& Objects.equals(o.getBranchId(), branchId)
								&& Objects.equals(o.getStatus(), status)) {
								out.add(o);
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
		} catch (InterruptedException ignored) {}
		return out;
    }

    @Override
    public List<Order> findByStatus(String status) {
		final List<Order> out = new ArrayList<>();
		final CountDownLatch latch = new CountDownLatch(1);
		db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
			@Override
			public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
				if (snapshot.exists()) {
					for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
						Object raw = child.getValue();
						if (raw instanceof Map) {
							Order o = fromFirebaseMap((Map<?, ?>) raw);
							if (o != null && Objects.equals(o.getStatus(), status)) {
								out.add(o);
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
		} catch (InterruptedException ignored) {}
		return out;
    }

    @Override
    public Order saveWithItems(Order order, List<OrderItem> items) {
        if (order.getId() == null)
            order.setId(newId());
        String key = String.valueOf(order.getId());
        order.setOrderItems(items);
		setValue("orders/" + key, toFirebaseMap(order));
        if (order.getRestaurantId() != null) {
			setValue("restaurants/" + order.getRestaurantId() + "/orders/" + key, toFirebaseMap(order));
        }
        if (order.getBranchId() != null) {
			setValue("branches/" + order.getBranchId() + "/orders/" + key, toFirebaseMap(order));
        }
        if (order.getGuestSessionId() != null) {
			setValue("tableSessions/" + order.getGuestSessionId() + "/orders/" + key, toFirebaseMap(order));
        }
        setValue("orderItems/" + key, items);
        return order;
    }

    @Override
    public Order save(Order order) {
        if (order.getId() == null)
            order.setId(newId());
        String key = String.valueOf(order.getId());
		setValue("orders/" + key, toFirebaseMap(order));
        if (order.getRestaurantId() != null) {
			setValue("restaurants/" + order.getRestaurantId() + "/orders/" + key, toFirebaseMap(order));
        }
        if (order.getBranchId() != null) {
			setValue("branches/" + order.getBranchId() + "/orders/" + key, toFirebaseMap(order));
        }
        if (order.getGuestSessionId() != null) {
			setValue("tableSessions/" + order.getGuestSessionId() + "/orders/" + key, toFirebaseMap(order));
        }
        return order;
    }

	private Optional<Order> getOrderAtPath(String path) {
		final CountDownLatch latch = new CountDownLatch(1);
		final List<Order> holder = new ArrayList<>(1);
		db().child(path).addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
			@Override
			public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
				if (snapshot.exists()) {
					Object raw = snapshot.getValue();
					if (raw instanceof Map) {
						Order o = fromFirebaseMap((Map<?, ?>) raw);
						if (o != null) holder.add(o);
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
		} catch (InterruptedException ignored) {}
		return holder.isEmpty() ? Optional.empty() : Optional.ofNullable(holder.get(0));
	}

	private Map<String, Object> toFirebaseMap(Order order) {
		Map<String, Object> m = new HashMap<>();
		m.put("id", order.getId());
        m.put("restaurantId", order.getRestaurantId());
        m.put("tableId", order.getTableId());
        m.put("branchId", order.getBranchId());
        m.put("guestSessionId", order.getGuestSessionId());
        m.put("status", order.getStatus());
        m.put("createdBy", order.getCreatedBy());
        m.put("totalCents", order.getTotalCents());
        m.put("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
        m.put("updatedAt", order.getUpdatedAt() != null ? order.getUpdatedAt().toString() : null);
        m.put("version", order.getVersion());
		m.put("orderItems", order.getOrderItems());
		return m;
	}

	private Order fromFirebaseMap(Map<?, ?> map) {
		try {
			Order o = new Order();
			o.setId(asLong(map.get("id")));
			o.setRestaurantId(asLong(map.get("restaurantId")));
            o.setTableId(asLong(map.get("tableId")));
			o.setBranchId(asLong(map.get("branchId")));
			o.setGuestSessionId(asString(map.get("guestSessionId")));
			o.setStatus(asString(map.get("status")));
			o.setCreatedBy(asString(map.get("createdBy")));
			o.setTotalCents(asLong(map.get("totalCents")));
			o.setCreatedAt(parseInstant(asString(map.get("createdAt"))));
			o.setUpdatedAt(parseInstant(asString(map.get("updatedAt"))));
			o.setVersion(asLong(map.get("version")));
			Object items = map.get("orderItems");
			if (items instanceof List) {
				List<?> rawList = (List<?>) items;
				List<OrderItem> converted = new ArrayList<>();
				for (Object it : rawList) {
					if (it instanceof Map) {
						Map<?, ?> im = (Map<?, ?>) it;
						OrderItem oi = new OrderItem();
						oi.setId(asLong(im.get("id")));
						oi.setOrderId(asLong(im.get("orderId")));
						oi.setMenuItemId(asLong(im.get("menuItemId")));
						Object q = im.get("qty");
						if (q instanceof Number) oi.setQty(((Number) q).intValue());
						else if (q != null) {
							try { oi.setQty(Integer.parseInt(String.valueOf(q))); } catch (NumberFormatException ignored) {}
						}
						oi.setPriceCents(asLong(im.get("priceCents")));
						converted.add(oi);
					}
				}
				o.setOrderItems(converted);
			}
			return o;
		} catch (Exception e) {
			return null;
		}
	}

	private static String asString(Object o) {
		return o == null ? null : String.valueOf(o);
	}

	private static Long asLong(Object o) {
		if (o == null) return null;
		if (o instanceof Number) return ((Number) o).longValue();
		try { return Long.parseLong(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
	}

	private static Instant parseInstant(String s) {
		if (s == null || s.isEmpty()) return null;
        try {
		    return Instant.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
	}

    @Override
    public long count() {
        final long[] count = { 0 };
        db().child("orders").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                count[0] = snapshot.exists() ? snapshot.getChildrenCount() : 0;
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
            }
        });
        try {
            Thread.sleep(50);
        } catch (InterruptedException ignored) {
        }
        return count[0];
    }
}
