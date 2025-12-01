package com.Plateful.Plateful.modules.qr.infra.firebase;

import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.modules.qr.domain.port.TableReadPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class QRTableReadAdapter extends AbstractFirebaseRepository implements TableReadPort {

    @Autowired
    public QRTableReadAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public Optional<TableEntity> findById(Long id) {
        return getOnce(db().child("tables").child(String.valueOf(id)), TableEntity.class);
    }
}
