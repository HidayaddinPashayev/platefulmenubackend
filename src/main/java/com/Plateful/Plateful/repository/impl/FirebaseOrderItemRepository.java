package com.Plateful.Plateful.repository.impl;

import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.repository.OrderItemRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FirebaseOrderItemRepository extends AbstractFirebaseRepository implements OrderItemRepository {

    @Autowired
    public FirebaseOrderItemRepository(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return getList(db().child("orderItems").child(String.valueOf(orderId)), OrderItem.class);
    }
}
