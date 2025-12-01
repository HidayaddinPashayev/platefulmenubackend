package com.Plateful.Plateful.modules.kitchen.infra.firebase;

import com.Plateful.Plateful.entity.KitchenSession;
import com.Plateful.Plateful.modules.kitchen.domain.port.KitchenSessionRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class FirebaseKitchenSessionRepositoryAdapter extends AbstractFirebaseRepository implements KitchenSessionRepositoryPort {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseKitchenSessionRepositoryAdapter.class);
    private static final String SESSIONS_PATH = "kitchenSessions";
    private static final String TOKEN_INDEX_PATH = "kitchenSessionsByToken";

    @Autowired
    public FirebaseKitchenSessionRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    @Override
    public KitchenSession save(KitchenSession session) {
        if (session == null) {
            throw new IllegalArgumentException("KitchenSession cannot be null");
        }
        if (session.getToken() == null || session.getToken().isBlank()) {
            throw new IllegalArgumentException("KitchenSession token must not be null or blank");
        }
        if (session.getBranchId() == null) {
            throw new IllegalArgumentException("KitchenSession branchId must not be null");
        }
        
        // Ensure ID is set
        if (session.getId() == null) {
            session.setId(newId().toString());
            logger.debug("Generated new session ID: {}", session.getId());
        }
        
        // Ensure timestamps are set
        Instant now = Instant.now();
        if (session.getCreatedAt() == null) {
            session.setCreatedAt(now);
        }
        if (session.getExpiresAt() == null) {
            throw new IllegalArgumentException("KitchenSession expiresAt must not be null");
        }
        
        // Ensure active flag is set
        if (session.getActive() == null) {
            session.setActive(true);
        }
        
        String sessionId = session.getId();
        String token = session.getToken();
        String sessionPath = SESSIONS_PATH + "/" + sessionId;
        String tokenIndexPath = TOKEN_INDEX_PATH + "/" + token;
        
        try {
            // Step 1: Save full session object to kitchenSessions/{sessionId}
            Map<String, Object> firebaseMap = toFirebaseMap(session);
            logger.debug("Saving KitchenSession to Firebase path: {}", sessionPath);
            setValue(sessionPath, firebaseMap);
            logger.debug("Session data written successfully to: {}", sessionPath);
            
            // Step 2: Save token index - CRITICAL: Store ONLY the raw sessionId string, NOT an object
            logger.debug("Saving token index to Firebase path: {} with value: {}", tokenIndexPath, sessionId);
            try {
                // IMPORTANT: Pass raw String, not wrapped in Map/Object
                setValue(tokenIndexPath, sessionId);
                logger.debug("Token index written successfully to: {}", tokenIndexPath);
            } catch (Exception indexException) {
                logger.error("ERROR: Failed to write KitchenSession index for token={}: {}", 
                    token, indexException.getMessage(), indexException);
                throw new RuntimeException("Failed to write KitchenSession token index to Firebase: " + 
                    indexException.getMessage(), indexException);
            }
            
            logger.info("Saved KitchenSession OK: id={}, token={}, branchId={}, indexWritten=true", 
                sessionId, token, session.getBranchId());
            
            // Step 3: Verify the token index was saved correctly by reading it back
            logger.debug("Verifying token index was saved correctly...");
            Optional<String> verificationOpt = getOnce(db().child(TOKEN_INDEX_PATH).child(token), String.class);
            if (verificationOpt.isEmpty() || !sessionId.equals(verificationOpt.get())) {
                logger.error("ERROR: Token index validation failed immediately after write. " +
                    "Expected sessionId: {}, Found: {}", sessionId, verificationOpt.orElse("null"));
                throw new RuntimeException("Token index validation failed: index not found or value mismatch");
            }
            logger.debug("Token index verification successful: sessionId={}", sessionId);
            
            return session;
        } catch (RuntimeException e) {
            // Re-throw our custom exceptions
            throw e;
        } catch (Exception e) {
            logger.error("Failed to save KitchenSession id {}: {}", session.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to save KitchenSession to Firebase: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<KitchenSession> findByToken(String token) {
        if (token == null || token.isBlank()) {
            logger.warn("[KDS-DEBUG] findByToken called with null or blank token");
            return Optional.empty();
        }
        
        logger.info("[KDS-DEBUG] Looking up KitchenSession by token: {}", token);
        String tokenIndexPath = TOKEN_INDEX_PATH + "/" + token;
        logger.debug("[KDS-DEBUG] Checking token index at path: {}", tokenIndexPath);
        
        try {
            // First get the session ID from token index
            Optional<String> sessionIdOpt = getOnce(db().child(TOKEN_INDEX_PATH).child(token), String.class);
            if (sessionIdOpt.isEmpty()) {
                logger.warn("[KDS-DEBUG] No session ID found in token index for token: {} (path: {})", token, tokenIndexPath);
                return Optional.empty();
            }
            
            String sessionId = sessionIdOpt.get();
            if (sessionId == null || sessionId.isBlank()) {
                logger.warn("[KDS-DEBUG] Session ID from token index is null or blank for token: {}", token);
                return Optional.empty();
            }
            
            logger.info("[KDS-DEBUG] Found session ID {} for token {}, loading session data", sessionId, token);
            
            // Get session data as Map using proper Firebase deserialization
            String sessionPath = SESSIONS_PATH + "/" + sessionId;
            logger.debug("[KDS-DEBUG] Loading session data from path: {}", sessionPath);
            Optional<Map<String, Object>> sessionMapOpt = getOnceAsMap(db().child(SESSIONS_PATH).child(sessionId));
            if (sessionMapOpt.isEmpty()) {
                logger.warn("[KDS-DEBUG] Session data not found for sessionId: {} (token: {}) at path: {}", 
                    sessionId, token, sessionPath);
                return Optional.empty();
            }
            
            Map<String, Object> sessionMap = sessionMapOpt.get();
            if (sessionMap == null || sessionMap.isEmpty()) {
                logger.warn("[KDS-DEBUG] Session map is null or empty for sessionId: {} (token: {})", sessionId, token);
                return Optional.empty();
            }
            
            logger.debug("[KDS-DEBUG] Session map loaded successfully, deserializing...");
            KitchenSession session = fromFirebaseMap(sessionMap, token);
            
            logger.info("[KDS-DEBUG] Successfully loaded KitchenSession for token: {}, sessionId: {}, branchId: {}", 
                token, session.getId(), session.getBranchId());
            return Optional.of(session);
            
        } catch (Exception e) {
            logger.error("[KDS-DEBUG] Error loading KitchenSession by token {}: {}", token, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public void deactivate(KitchenSession session) {
        if (session == null || session.getId() == null) {
            return;
        }
        session.setActive(false);
        save(session);
    }

    @Override
    public void deleteExpiredSessions() {
        // This could be implemented as a scheduled task
        // For now, we'll just mark it as a placeholder
        // Expired sessions are checked at access time
    }

    /**
     * Serialize KitchenSession to Firebase Map.
     * Ensures all required fields are present and properly formatted.
     */
    private Map<String, Object> toFirebaseMap(KitchenSession session) {
        if (session == null) {
            throw new IllegalArgumentException("KitchenSession cannot be null");
        }
        if (session.getId() == null || session.getId().isBlank()) {
            throw new IllegalArgumentException("KitchenSession id cannot be null or blank");
        }
        if (session.getToken() == null || session.getToken().isBlank()) {
            throw new IllegalArgumentException("KitchenSession token cannot be null or blank");
        }
        if (session.getBranchId() == null) {
            throw new IllegalArgumentException("KitchenSession branchId cannot be null");
        }
        if (session.getExpiresAt() == null) {
            throw new IllegalArgumentException("KitchenSession expiresAt cannot be null");
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", session.getId());
        map.put("branchId", session.getBranchId());
        map.put("token", session.getToken());
        
        // Ensure timestamps are always set
        Instant createdAt = session.getCreatedAt() != null ? session.getCreatedAt() : Instant.now();
        map.put("createdAt", createdAt.toString());
        map.put("expiresAt", session.getExpiresAt().toString());
        
        // Ensure active flag is set
        map.put("active", session.getActive() != null ? session.getActive() : true);
        
        return map;
    }

    /**
     * Get Firebase data as Map with proper type handling.
     */
    @SuppressWarnings("unchecked")
    private Optional<Map<String, Object>> getOnceAsMap(com.google.firebase.database.DatabaseReference ref) {
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        final java.util.List<Map<String, Object>> holder = new java.util.ArrayList<>(1);
        ref.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Object value = snapshot.getValue();
                    if (value instanceof Map) {
                        try {
                            Map<String, Object> map = (Map<String, Object>) value;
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
            latch.await(5, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Interrupted while waiting for Firebase read");
        }
        return holder.isEmpty() ? Optional.empty() : Optional.ofNullable(holder.get(0));
    }

    /**
     * Deserialize KitchenSession from Firebase Map.
     * NEVER returns null - throws exception if deserialization fails.
     * 
     * @param map Firebase data map
     * @param expectedToken Expected token for validation
     * @return KitchenSession object (never null)
     * @throws IllegalArgumentException if map is invalid or required fields are missing
     */
    private KitchenSession fromFirebaseMap(Map<String, Object> map, String expectedToken) {
        if (map == null || map.isEmpty()) {
            throw new IllegalArgumentException("Firebase map is null or empty");
        }
        
        try {
            KitchenSession session = new KitchenSession();
            
            // Parse id - REQUIRED
            String id = asString(map.get("id"));
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("id is missing or blank in Firebase data");
            }
            session.setId(id);
            
            // Parse branchId - REQUIRED
            Long branchId = asLong(map.get("branchId"));
            if (branchId == null) {
                throw new IllegalArgumentException("branchId is missing or invalid in Firebase data");
            }
            session.setBranchId(branchId);
            
            // Parse token - REQUIRED
            String token = asString(map.get("token"));
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException("token is missing or blank in Firebase data");
            }
            if (expectedToken != null && !expectedToken.equals(token)) {
                throw new IllegalArgumentException(
                    String.format("Token mismatch: expected %s, found %s", expectedToken, token));
            }
            session.setToken(token);
            
            // Parse timestamps - REQUIRED
            Instant createdAt = parseInstant(asString(map.get("createdAt")));
            Instant expiresAt = parseInstant(asString(map.get("expiresAt")));
            
            if (createdAt == null) {
                logger.warn("createdAt is missing for session id {}, using current time", id);
                createdAt = Instant.now();
            }
            if (expiresAt == null) {
                throw new IllegalArgumentException("expiresAt is missing in Firebase data");
            }
            
            session.setCreatedAt(createdAt);
            session.setExpiresAt(expiresAt);
            
            // Parse active flag - OPTIONAL (defaults to true)
            Object active = map.get("active");
            if (active instanceof Boolean) {
                session.setActive((Boolean) active);
            } else if (active != null) {
                session.setActive(Boolean.parseBoolean(String.valueOf(active)));
            } else {
                session.setActive(true); // Default to active if not specified
            }
            
            logger.debug("Successfully deserialized KitchenSession id: {}, token: {}", id, token);
            return session;
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid KitchenSession data in Firebase: {}", e.getMessage());
            throw e; // Re-throw validation errors
        } catch (Exception e) {
            logger.error("Unexpected error deserializing KitchenSession: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to deserialize KitchenSession from Firebase: " + e.getMessage(), e);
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

