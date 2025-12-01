package com.Plateful.Plateful.repository.impl;

import com.google.api.core.ApiFuture;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public abstract class AbstractFirebaseRepository {

    private static final Logger log = LoggerFactory.getLogger(AbstractFirebaseRepository.class);
    private static final long WRITE_TIMEOUT_SECONDS = 5L;

    private final DatabaseReference rootRef;

    protected AbstractFirebaseRepository(DatabaseReference rootRef) {
        this.rootRef = rootRef;
    }

    protected DatabaseReference db() {
        return rootRef;
    }

    protected void setValue(String path, Object value) {
        DatabaseReference targetRef = db().child(path);
        ApiFuture<Void> future = targetRef.setValueAsync(value);
        try {
            future.get(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while writing to Firebase path: " + targetRef.getPath(), ex);
        } catch (TimeoutException ex) {
            log.warn("Timed out waiting for Firebase write at {}", targetRef.getPath());
            throw new RuntimeException("Timed out writing to Firebase path: " + targetRef.getPath(), ex);
        } catch (ExecutionException ex) {
            throw new RuntimeException("Failed to write to Firebase path: " + targetRef.getPath(), ex.getCause());
        }
    }

    protected Long newId() {
        return System.currentTimeMillis();
    }

    protected <T> Optional<T> getOnce(DatabaseReference ref, Class<T> clazz) {
        final CountDownLatch latch = new CountDownLatch(1);
        final List<T> holder = new ArrayList<>(1);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    holder.add(snapshot.getValue(clazz));
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                latch.countDown();
            }
        });
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
        }
        return holder.isEmpty() ? Optional.empty() : Optional.ofNullable(holder.get(0));
    }

    protected <T> List<T> getList(DatabaseReference ref, Class<T> clazz) {
        final CountDownLatch latch = new CountDownLatch(1);
        final List<T> list = new ArrayList<>();
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        T v = child.getValue(clazz);
                        if (v != null)
                            list.add(v);
                    }
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                latch.countDown();
            }
        });
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
        }
        return list;
    }
}
