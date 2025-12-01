package com.Plateful.Plateful.modules.superadmin.domain;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Canonical platform roles for the Superadmin dashboard.
 * <p>
 * We support legacy authorities (ROLE_ADMIN/ROLE_WAITER) in addition to the
 * new explicit hierarchy (SUPERADMIN > BRANCH_MANAGER > POS_STAFF).
 */
public enum PlatformRole {

    SUPERADMIN(3, "ROLE_SUPERADMIN"),
    BRANCH_MANAGER(2, "ROLE_BRANCH_MANAGER", "ROLE_ADMIN"),
    POS_STAFF(1, "ROLE_POS_STAFF", "ROLE_WAITER", "ROLE_KITCHEN"),
    UNKNOWN(0, "UNKNOWN");

    private final int hierarchyRank;
    private final Set<String> authorities;

    PlatformRole(int hierarchyRank, String... authorities) {
        this.hierarchyRank = hierarchyRank;
        this.authorities = new HashSet<>(Arrays.asList(authorities));
    }

    public static PlatformRole fromAuthority(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return UNKNOWN;
        }
        String normalized = rawRole.startsWith("ROLE_")
                ? rawRole.trim().toUpperCase(Locale.ROOT)
                : ("ROLE_" + rawRole.trim().toUpperCase(Locale.ROOT));
        return Arrays.stream(values())
                .filter(role -> role.authorities.stream().anyMatch(normalized::equals))
                .findFirst()
                .orElse(UNKNOWN);
    }

    public boolean canPerform(PlatformRole capability) {
        Objects.requireNonNull(capability, "Capability role is required");
        return this.hierarchyRank >= capability.hierarchyRank;
    }

    public String primaryAuthority() {
        return authorities.iterator().next();
    }
}
