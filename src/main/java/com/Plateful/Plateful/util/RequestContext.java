package com.Plateful.Plateful.util;

/**
 * Thread-local request context to store auth-related metadata extracted from JWT
 */
public class RequestContext {

    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> RESTAURANT_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> BRANCH_ID_HOLDER = new ThreadLocal<>();

    private RequestContext() {
        // Utility class
    }

    public static void setRole(String role) {
        ROLE_HOLDER.set(role);
    }

    public static String getRole() {
        return ROLE_HOLDER.get();
    }

    public static void setRestaurantId(Long restaurantId) {
        RESTAURANT_ID_HOLDER.set(restaurantId);
    }

    public static Long getRestaurantId() {
        return RESTAURANT_ID_HOLDER.get();
    }

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void setUsername(String username) {
        USERNAME_HOLDER.set(username);
    }

    public static String getUsername() {
        return USERNAME_HOLDER.get();
    }

    public static void setBranchId(Long branchId) {
        BRANCH_ID_HOLDER.set(branchId);
    }

    public static Long getBranchId() {
        return BRANCH_ID_HOLDER.get();
    }

    public static void clear() {
        ROLE_HOLDER.remove();
        RESTAURANT_ID_HOLDER.remove();
        USER_ID_HOLDER.remove();
        USERNAME_HOLDER.remove();
        BRANCH_ID_HOLDER.remove();
    }
}


