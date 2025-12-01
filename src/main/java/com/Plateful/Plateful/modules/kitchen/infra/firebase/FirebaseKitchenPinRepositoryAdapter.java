package com.Plateful.Plateful.modules.kitchen.infra.firebase;

import com.Plateful.Plateful.entity.KitchenPin;
import com.Plateful.Plateful.modules.kitchen.domain.port.KitchenPinRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.format.DateTimeParseException;

@Repository
public class FirebaseKitchenPinRepositoryAdapter extends AbstractFirebaseRepository implements KitchenPinRepositoryPort {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseKitchenPinRepositoryAdapter.class);
    private static final String FIREBASE_PATH = "kitchenPins";

    @Autowired
    public FirebaseKitchenPinRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public java.util.Optional<KitchenPin> findByBranchId(Long branchId) {
        if (branchId == null) {
            logger.warn("findByBranchId called with null branchId");
            return java.util.Optional.empty();
        }
        
        String path = FIREBASE_PATH + "/" + branchId;
        logger.debug("Looking up KitchenPin at path: {}", path);
        
        try {
            // Get as Map using proper Firebase deserialization
            java.util.Optional<java.util.Map<String, Object>> pinMapOpt = getOnceAsMap(db().child(FIREBASE_PATH).child(String.valueOf(branchId)));
            
            if (pinMapOpt.isEmpty()) {
                logger.debug("No KitchenPin found at path: {}", path);
                return java.util.Optional.empty();
            }
            
            java.util.Map<String, Object> pinMap = pinMapOpt.get();
            if (pinMap.isEmpty()) {
                logger.warn("KitchenPin map is empty at path: {}", path);
                return java.util.Optional.empty();
            }
            
            KitchenPin pin = fromFirebaseMap(pinMap, branchId);
            
            logger.debug("Successfully loaded KitchenPin for branchId: {}", branchId);
            return java.util.Optional.of(pin);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid KitchenPin data for branchId {}: {}", branchId, e.getMessage());
            return java.util.Optional.empty();
        } catch (Exception e) {
            logger.error("Error loading KitchenPin for branchId {}: {}", branchId, e.getMessage(), e);
            return java.util.Optional.empty();
        }
    }

    @Override
    public KitchenPin save(KitchenPin pin) {
        if (pin == null || pin.getBranchId() == null) {
            throw new IllegalArgumentException("KitchenPin and branchId must not be null");
        }
        if (pin.getHashedPin() == null || pin.getHashedPin().isBlank()) {
            throw new IllegalArgumentException("KitchenPin hashedPin must not be null or blank");
        }
        
        // Ensure timestamps are set
        Instant now = Instant.now();
        if (pin.getCreatedAt() == null) {
            pin.setCreatedAt(now);
            logger.debug("Setting createdAt for new KitchenPin branchId: {}", pin.getBranchId());
        }
        pin.setUpdatedAt(now);
        
        String key = String.valueOf(pin.getBranchId());
        String path = FIREBASE_PATH + "/" + key;
        
        try {
            java.util.Map<String, Object> firebaseMap = toFirebaseMap(pin);
            logger.info("Saving KitchenPin to Firebase path: {} (branchId: {})", path, pin.getBranchId());
            logger.debug("KitchenPin data: hashedPin length={}, createdAt={}, updatedAt={}", 
                pin.getHashedPin().length(), pin.getCreatedAt(), pin.getUpdatedAt());
            
            // Save to Firebase (this waits for completion with timeout)
            setValue(path, firebaseMap);
            logger.info("Firebase write completed for KitchenPin at path: {}", path);
            
            // Verify the PIN was saved correctly by reading it back immediately
            logger.debug("Verifying PIN was saved correctly by reading back from Firebase...");
            java.util.Optional<java.util.Map<String, Object>> verificationOpt = 
                getOnceAsMap(db().child(FIREBASE_PATH).child(key));
            
            if (verificationOpt.isEmpty()) {
                logger.error("CRITICAL: KitchenPin was not found in Firebase after save! Path: {}", path);
                throw new RuntimeException("Failed to verify KitchenPin was saved to Firebase. " +
                    "The PIN may not have been persisted. Path: " + path);
            }
            
            java.util.Map<String, Object> verificationMap = verificationOpt.get();
            String savedHashedPin = asString(verificationMap.get("hashedPin"));
            
            if (savedHashedPin == null || !savedHashedPin.equals(pin.getHashedPin())) {
                logger.error("CRITICAL: KitchenPin hashedPin mismatch after save! Expected length: {}, Found: {}", 
                    pin.getHashedPin().length(), savedHashedPin != null ? savedHashedPin.length() : "null");
                throw new RuntimeException("Failed to verify KitchenPin hashedPin was saved correctly. " +
                    "The PIN may be corrupted. Path: " + path);
            }
            
            logger.info("✅ Successfully saved and verified KitchenPin for branchId: {} at path: {}", 
                pin.getBranchId(), path);
            return pin;
            
        } catch (RuntimeException e) {
            // Re-throw our custom exceptions
            throw e;
        } catch (Exception e) {
            logger.error("Failed to save KitchenPin for branchId {} to path {}: {}", 
                pin.getBranchId(), path, e.getMessage(), e);
            throw new RuntimeException("Failed to save KitchenPin to Firebase: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteByBranchId(Long branchId) {
        if (branchId == null) {
            return;
        }
        setValue("kitchenPins/" + branchId, null);
    }

    /**
     * Serialize KitchenPin to Firebase Map.
     * Ensures all required fields are present and properly formatted.
     */
    private java.util.Map<String, Object> toFirebaseMap(KitchenPin pin) {
        if (pin == null) {
            throw new IllegalArgumentException("KitchenPin cannot be null");
        }
        if (pin.getBranchId() == null) {
            throw new IllegalArgumentException("KitchenPin branchId cannot be null");
        }
        if (pin.getHashedPin() == null || pin.getHashedPin().isBlank()) {
            throw new IllegalArgumentException("KitchenPin hashedPin cannot be null or blank");
        }
        
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("branchId", pin.getBranchId());
        map.put("hashedPin", pin.getHashedPin());
        
        // Ensure timestamps are always set
        Instant createdAt = pin.getCreatedAt() != null ? pin.getCreatedAt() : Instant.now();
        Instant updatedAt = pin.getUpdatedAt() != null ? pin.getUpdatedAt() : Instant.now();
        
        map.put("createdAt", createdAt.toString());
        map.put("updatedAt", updatedAt.toString());
        
        return map;
    }

    /**
     * Get Firebase data as Map with proper type handling.
     */
    @SuppressWarnings("unchecked")
    private java.util.Optional<java.util.Map<String, Object>> getOnceAsMap(com.google.firebase.database.DatabaseReference ref) {
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        final java.util.List<java.util.Map<String, Object>> holder = new java.util.ArrayList<>(1);
        ref.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Object value = snapshot.getValue();
                    if (value instanceof java.util.Map) {
                        try {
                            java.util.Map<String, Object> map = (java.util.Map<String, Object>) value;
                            holder.add(map);
                        } catch (ClassCastException e) {
                            logger.warn("Failed to cast Firebase value to Map<String, Object>: {}", e.getMessage());
                        }
                    }
                }
                latch.countDown();
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                logger.warn("Firebase read cancelled: {}", error.getMessage());
                latch.countDown();
            }
        });
        try {
            boolean completed = latch.await(5, java.util.concurrent.TimeUnit.SECONDS);
            if (!completed) {
                logger.warn("Timeout waiting for Firebase read operation");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Interrupted while waiting for Firebase read");
        }
        return holder.isEmpty() ? java.util.Optional.empty() : java.util.Optional.ofNullable(holder.getFirst());
    }

    /**
     * Deserialize KitchenPin from Firebase Map.
     * NEVER returns null - throws exception if deserialization fails.
     * 
     * @param map Firebase data map
     * @param expectedBranchId Expected branchId for validation
     * @return KitchenPin object (never null)
     * @throws IllegalArgumentException if map is invalid or required fields are missing
     */
    private KitchenPin fromFirebaseMap(java.util.Map<String, Object> map, Long expectedBranchId) {
        if (map == null || map.isEmpty()) {
            throw new IllegalArgumentException("Firebase map is null or empty");
        }
        
        try {
            KitchenPin pin = new KitchenPin();
            
            // Parse branchId - REQUIRED
            Long branchId = asLong(map.get("branchId"));
            if (branchId == null) {
                throw new IllegalArgumentException("branchId is missing or invalid in Firebase data");
            }
            if (expectedBranchId != null && !expectedBranchId.equals(branchId)) {
                throw new IllegalArgumentException(
                    String.format("BranchId mismatch: expected %d, found %d", expectedBranchId, branchId));
            }
            pin.setBranchId(branchId);
            
            // Parse hashedPin - REQUIRED
            String hashedPin = asString(map.get("hashedPin"));
            if (hashedPin == null || hashedPin.isBlank()) {
                throw new IllegalArgumentException("hashedPin is missing or blank in Firebase data");
            }
            pin.setHashedPin(hashedPin);
            
            // Parse timestamps - OPTIONAL but should be set
            Instant createdAt = parseInstant(asString(map.get("createdAt")));
            Instant updatedAt = parseInstant(asString(map.get("updatedAt")));
            
            if (createdAt == null) {
                logger.warn("createdAt is missing for branchId {}, using current time", branchId);
                createdAt = Instant.now();
            }
            if (updatedAt == null) {
                logger.warn("updatedAt is missing for branchId {}, using createdAt", branchId);
                updatedAt = createdAt;
            }
            
            pin.setCreatedAt(createdAt);
            pin.setUpdatedAt(updatedAt);
            
            logger.debug("Successfully deserialized KitchenPin for branchId: {}", branchId);
            return pin;
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid KitchenPin data in Firebase: {}", e.getMessage());
            throw e; // Re-throw validation errors
        } catch (Exception e) {
            logger.error("Unexpected error deserializing KitchenPin: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to deserialize KitchenPin from Firebase: " + e.getMessage(), e);
        }
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static Long asLong(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).longValue();
        try {
            return Long.parseLong(String.valueOf(o));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant parseInstant(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return Instant.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

