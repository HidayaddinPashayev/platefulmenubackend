package com.Plateful.Plateful.modules.user.infra.firebase;

import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.impl.AbstractFirebaseRepository;
import com.google.firebase.database.DatabaseReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Repository
public class FirebaseUserRepositoryAdapter extends AbstractFirebaseRepository implements UserRepositoryPort {

    @Autowired
    public FirebaseUserRepositoryAdapter(DatabaseReference rootRef) {
        super(rootRef);
    }

    /**
     * Encode email for use as Firebase path key
     * Firebase paths cannot contain '.', '#', '$', '[', or ']'
     * Uses Base64 URL-safe encoding to handle all email characters safely
     */
    private String encodeEmailForFirebase(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        String normalizedEmail = email.trim().toLowerCase();
        // Use Base64 URL-safe encoding (no padding) to make email Firebase-safe
        byte[] bytes = normalizedEmail.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return encoded;
    }

    /**
     * Decode email from Firebase path key
     * Reserved for future use (e.g., when iterating over user keys)
     */
    @SuppressWarnings("unused")
    private String decodeEmailFromFirebase(String encodedEmail) {
        if (encodedEmail == null || encodedEmail.trim().isEmpty()) {
            return null;
        }
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(encodedEmail);
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            // If decoding fails, try to treat as legacy username format
            return encodedEmail;
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        // Normalize email (lowercase, trim) and encode for Firebase path
        String normalizedEmail = email.trim().toLowerCase();
        String encodedEmail = encodeEmailForFirebase(normalizedEmail);
        Optional<User> user = getOnce(db().child("users").child(encodedEmail), User.class);
        
        // Ensure the decoded email matches (for safety)
        if (user.isPresent() && user.get().getEmail() != null 
            && !normalizedEmail.equals(user.get().getEmail().trim().toLowerCase())) {
            // Email mismatch - return empty (shouldn't happen but safety check)
            return Optional.empty();
        }
        
        return user;
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public User save(User user) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("email required");
        }
        // Normalize email (lowercase, trim) for storage
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        user.setEmail(normalizedEmail);
        
        // Encode email for Firebase path key
        String encodedEmail = encodeEmailForFirebase(normalizedEmail);
        setValue("users/" + encodedEmail, user);
        return user;
    }

    @Override
    public void deleteByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String encodedEmail = encodeEmailForFirebase(normalizedEmail);
        setValue("users/" + encodedEmail, null);
    }

    @Override
    public List<User> findAll() {
        return getList(db().child("users"), User.class);
    }

    // Legacy support - maps to email lookup
    @Override
    @Deprecated
    public Optional<User> findByUsername(String username) {
        return findByEmail(username); // Treat username as email for backward compatibility
    }

    @Override
    @Deprecated
    public boolean existsByUsername(String username) {
        return existsByEmail(username);
    }

    @Override
    @Deprecated
    public void deleteByUsername(String username) {
        deleteByEmail(username);
    }
}
