package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Branch model stored in Firebase.
 * Each branch belongs to a restaurant and has exactly one ADMIN assigned.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Branch {

    private Long id;
    private String name;
    private Long restaurantId;
    private Long adminUserId; // The ADMIN user assigned to this branch
}

