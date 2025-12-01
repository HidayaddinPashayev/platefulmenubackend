package com.Plateful.Plateful.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Service for token generation and validation
 * Handles secret key management with automatic extension for dev environments
 */
@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
    private static final String DEFAULT_DEV_SECRET = "dev-secret-change-me";
    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${jwt.secret:dev-secret-change-me}")
    private String secret;

    @Value("${jwt.expiration:86400000}") // Default: 24 hours
    private Long expiration;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    /**
     * Get the signing key from secret with automatic extension for dev
     */
    private SecretKey getSigningKey() {
        String processedSecret = processSecret(secret);
        byte[] keyBytes = processedSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Process secret: auto-extend for dev if too short, fail for prod if too short
     */
    private String processSecret(String rawSecret) {
        boolean isDev = "dev".equals(activeProfile) || activeProfile.contains("dev");
        boolean isDefaultSecret = DEFAULT_DEV_SECRET.equals(rawSecret);
        
        if (rawSecret.length() < MIN_SECRET_LENGTH) {
            if (isDev && isDefaultSecret) {
                // Auto-extend default dev secret with warning
                String extended = extendSecret(rawSecret);
                logger.warn("JWT secret is too short (< {} bytes). Auto-extended for dev environment. " +
                        "For production, set JWT_SECRET environment variable to at least {} characters.",
                        MIN_SECRET_LENGTH, MIN_SECRET_LENGTH);
                logger.info("Using extended secret for JWT signing (dev mode only)");
                return extended;
            } else if (isDev) {
                // Dev but custom secret - auto-extend with warning
                String extended = extendSecret(rawSecret);
                logger.warn("JWT secret is too short (< {} bytes). Auto-extended. " +
                        "Consider using a longer secret (at least {} characters).",
                        MIN_SECRET_LENGTH, MIN_SECRET_LENGTH);
                return extended;
            } else {
                // Production - fail fast
                throw new IllegalStateException(
                        String.format("JWT secret must be at least %d characters long. " +
                                "Current length: %d. Set JWT_SECRET environment variable.",
                                MIN_SECRET_LENGTH, rawSecret.length()));
            }
        }
        
        return rawSecret;
    }

    /**
     * Extend secret by repeating until it reaches minimum length
     */
    private String extendSecret(String secret) {
        if (secret.length() >= MIN_SECRET_LENGTH) {
            return secret;
        }
        StringBuilder extended = new StringBuilder(secret);
        while (extended.length() < MIN_SECRET_LENGTH) {
            extended.append(secret);
        }
        return extended.substring(0, MIN_SECRET_LENGTH);
    }

    /**
     * Extract email from token (subject is now email instead of username)
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract username from token (deprecated - for backward compatibility)
     */
    @Deprecated
    public String extractUsername(String token) {
        return extractEmail(token);
    }

    /**
     * Extract expiration date from token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract a specific claim from token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Check if token is expired
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Generate token for user with username and role
     */
    public String generateToken(String username, String role) {
        return generateToken(username, role, null, null, null);
    }

    /**
     * Generate token for user with username, role, restaurantId, and branchId
     */
    public String generateToken(String username, String role, Long restaurantId, Long branchId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        if (restaurantId != null) {
            claims.put("restaurantId", restaurantId);
        }
        if (branchId != null) {
            claims.put("branchId", branchId);
        }
        return createToken(claims, username);
    }


    /**
     * Create token with claims and subject
     */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Validate token
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Extract role from token
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    /**
     * Extract user ID from token
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        Object value = claims.get("userId");
        return toLong(value);
    }

    /**
     * Extract restaurant ID from token
     */
    public Long extractRestaurantId(String token) {
        Claims claims = extractAllClaims(token);
        return toLong(claims.get("restaurantId"));
    }

    /**
     * Extract branch ID from token (only for ADMIN, null for SUPERADMIN)
     */
    public Long extractBranchId(String token) {
        Claims claims = extractAllClaims(token);
        return toLong(claims.get("branchId"));
    }

    /**
     * Extract permissions from token
     */
    @SuppressWarnings("unchecked")
    public List<String> extractPermissions(String token) {
        Claims claims = extractAllClaims(token);
        Object permissionsObj = claims.get("permissions");
        if (permissionsObj instanceof List) {
            return (List<String>) permissionsObj;
        }
        return new java.util.ArrayList<>();
    }

    /**
     * Generate token for user with email, role, and tenant metadata.
     * Multi-tenant architecture: JWT includes userId, role, restaurantId, branchId, permissions
     */
    public String generateToken(String email, String role, Long userId, Long restaurantId, Long branchId, List<String> permissions) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        if (userId != null) {
            claims.put("userId", userId);
        }
        // restaurantId is mandatory for both SUPERADMIN and ADMIN
        if (restaurantId != null) {
            claims.put("restaurantId", restaurantId);
        }
        // branchId is only for ADMIN (null for SUPERADMIN)
        if (branchId != null) {
            claims.put("branchId", branchId);
        }
        // permissions list
        if (permissions != null && !permissions.isEmpty()) {
            claims.put("permissions", permissions);
        }
        return createToken(claims, email);
    }

    /**
     * Generate token for user with username, role, and optional contextual metadata (deprecated).
     */
    @Deprecated
    public String generateToken(String username, String role, Long userId, Long restaurantId, Long branchId) {
        return generateToken(username, role, userId, restaurantId, branchId, null);
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}