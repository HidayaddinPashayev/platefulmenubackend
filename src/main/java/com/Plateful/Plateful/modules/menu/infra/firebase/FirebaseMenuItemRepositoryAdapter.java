package com.Plateful.Plateful.modules.menu.infra.firebase;

import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class FirebaseMenuItemRepositoryAdapter extends AbstractFirebaseRepository implements MenuItemRepositoryPort {

    @Autowired
    public FirebaseMenuItemRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        return getOnce(db().child("menuItems").child(String.valueOf(id)), MenuItem.class);
    }

    @Override
    public List<MenuItem> findByRestaurantId(Long restaurantId) {
        return getList(db().child("restaurants").child(String.valueOf(restaurantId)).child("menuItems"),
                MenuItem.class);
    }

    @Override
    public List<MenuItem> findByRestaurantIdAndIsAvailable(Long restaurantId, boolean isAvailable) {
        List<MenuItem> all = findByRestaurantId(restaurantId);
        List<MenuItem> out = new ArrayList<>();
        for (MenuItem mi : all) {
            if (Boolean.TRUE.equals(mi.getIsAvailable()) == isAvailable)
                out.add(mi);
        }
        return out;
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        String key = String.valueOf(menuItem.getId() != null ? menuItem.getId() : newId());
        menuItem.setId(Long.valueOf(key));
        setValue("menuItems/" + key, menuItem);
        if (menuItem.getRestaurantId() != null) {
            setValue("restaurants/" + menuItem.getRestaurantId() + "/menuItems/" + key, menuItem);
        }
        return menuItem;
    }
}
