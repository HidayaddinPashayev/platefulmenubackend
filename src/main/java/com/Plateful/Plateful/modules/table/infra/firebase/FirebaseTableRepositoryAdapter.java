package com.Plateful.Plateful.modules.table.infra.firebase;

import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FirebaseTableRepositoryAdapter extends AbstractFirebaseRepository implements TableRepositoryPort {

    @Autowired
    public FirebaseTableRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<TableEntity> findById(Long id) {
        return getOnce(db().child("tables").child(String.valueOf(id)), TableEntity.class);
    }

    @Override
    public List<TableEntity> findByRestaurantId(Long restaurantId) {
        return getList(db().child("restaurants").child(String.valueOf(restaurantId)).child("tables"),
                TableEntity.class);
    }

    @Override
    public List<TableEntity> findByBranchId(Long branchId) {
        return getList(db().child("tables"), TableEntity.class).stream()
                .filter(table -> table != null && branchId.equals(table.getBranchId()))
                .toList();
    }

    @Override
    public TableEntity save(TableEntity table) {
        String key = String.valueOf(table.getId() != null ? table.getId() : newId());
        table.setId(Long.valueOf(key));
        setValue("tables/" + key, table);
        if (table.getRestaurantId() != null) {
            setValue("restaurants/" + table.getRestaurantId() + "/tables/" + key, table);
        }
        return table;
    }
}
