package com.Plateful.Plateful.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBlacklist {
    private static final Map<String, Long> blacklisted = new ConcurrentHashMap<>();

    public static void add(String token, long expiresAtMillis) {
        blacklisted.put(token, expiresAtMillis);
    }

    public static boolean contains(String token) {
        Long exp = blacklisted.get(token);
        if (exp == null) return false;
        if (exp < System.currentTimeMillis()) {
            blacklisted.remove(token);
            return false;
        }
        return true;
    }
}


