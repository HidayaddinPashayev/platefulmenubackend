package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Partial update payload for branch managers and POS staff managed by the Superadmin.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminUserUpdateRequest {

    private String password;

    /**
     * Optional role update. When null, role stays unchanged.
     */
    private String role;

    /**
     * Optional email update. When null, email stays unchanged.
     */
    private String email;

    /**
     * Optional branch reassignment.
     */
    private Long branchId;
}

