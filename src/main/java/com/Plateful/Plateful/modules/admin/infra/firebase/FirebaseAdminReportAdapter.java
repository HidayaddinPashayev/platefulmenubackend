package com.Plateful.Plateful.modules.admin.infra.firebase;

import com.Plateful.Plateful.modules.admin.domain.port.AdminReportPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class FirebaseAdminReportAdapter extends AbstractFirebaseRepository implements AdminReportPort {

    @Autowired
    public FirebaseAdminReportAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public long countOrders() {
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
