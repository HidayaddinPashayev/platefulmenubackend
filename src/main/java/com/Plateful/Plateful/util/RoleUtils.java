package com.Plateful.Plateful.util;

/**
 * Utility class for role formatting
 * Strips ROLE_ prefix when returning roles to frontend
 * Backend stores roles with ROLE_ prefix for Spring Security compatibility
 */
public class RoleUtils {

    private RoleUtils() {
        // Utility class
    }

    /**
     * Strip ROLE_ prefix from role for frontend responses
     * Example: ROLE_SUPERADMIN -> SUPERADMIN, ROLE_ADMIN -> ADMIN
     * 
     * @param role Role with or without ROLE_ prefix
     * @return Role without ROLE_ prefix
     */
    public static String stripRolePrefix(String role) {
        if (role == null || role.isBlank()) {
            return role;
        }
        String trimmed = role.trim();
        if (trimmed.toUpperCase().startsWith("ROLE_")) {
            return trimmed.substring(5); // Remove "ROLE_" prefix
        }
        return trimmed;
    }

    /**
     * Ensure role has ROLE_ prefix for internal storage and security checks
     * Example: SUPERADMIN -> ROLE_SUPERADMIN, ADMIN -> ROLE_ADMIN
     * 
     * @param role Role with or without ROLE_ prefix
     * @return Role with ROLE_ prefix (uppercase)
     */
    public static String ensureRolePrefix(String role) {
        if (role == null || role.isBlank()) {
            return role;
        }
        String trimmed = role.trim();
        if (!trimmed.toUpperCase().startsWith("ROLE_")) {
            return "ROLE_" + trimmed.toUpperCase();
        }
        return trimmed.toUpperCase();
    }
}
