package com.Plateful.Plateful.modules.qr.infra.firebase;

import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.modules.qr.domain.port.RestaurantReadPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class QRRestaurantReadAdapter extends AbstractFirebaseRepository implements RestaurantReadPort {

    @Autowired
    public QRRestaurantReadAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        return getOnce(db().child("restaurants_meta").child(String.valueOf(id)), Restaurant.class);
    }
}
