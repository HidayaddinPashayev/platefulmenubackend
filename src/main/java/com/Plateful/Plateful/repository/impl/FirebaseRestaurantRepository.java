package com.Plateful.Plateful.repository.impl;

import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.repository.RestaurantRepository;
import com.google.firebase.database.DatabaseReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FirebaseRestaurantRepository extends AbstractFirebaseRepository implements RestaurantRepository {

    private static final Logger log = LoggerFactory.getLogger(FirebaseRestaurantRepository.class);

    @Autowired
    public FirebaseRestaurantRepository(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        Optional<Restaurant> meta = getOnce(db().child("restaurants_meta").child(String.valueOf(id)), Restaurant.class);
        if (meta.isPresent()) {
            return meta;
        }
        Optional<Restaurant> direct = getOnce(db().child("restaurants").child(String.valueOf(id)), Restaurant.class);
        if (direct.isPresent()) {
            return direct;
        }
        Optional<Restaurant> nestedMeta = getOnce(db().child("restaurants").child(String.valueOf(id)).child("meta"), Restaurant.class);
        return nestedMeta;
    }

    @Override
    public Optional<Restaurant> findByOwnerUserId(Long ownerUserId) {
        if (ownerUserId == null) {
            return Optional.empty();
        }
        // Search through all restaurants to find one with matching ownerUserId
        // This is necessary because Firebase doesn't support querying by nested field efficiently
        List<Restaurant> allRestaurants = getList(db().child("restaurants"), Restaurant.class);
        return allRestaurants.stream()
                .filter(r -> r != null && ownerUserId.equals(r.getOwnerUserId()))
                .findFirst();
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        String key = String.valueOf(restaurant.getId() != null ? restaurant.getId() : newId());
        restaurant.setId(Long.valueOf(key));
        setValue("restaurants_meta/" + key, restaurant);
        setValue("restaurants/" + key, restaurant);
        setValue("restaurants/" + key + "/meta", restaurant);
        log.debug("Persisted restaurant {} - {}", key, restaurant.getName());
        return restaurant;
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }
        setValue("restaurants_meta/" + id, null);
        setValue("restaurants/" + id, null);
        log.debug("Deleted restaurant {}", id);
    }
}
