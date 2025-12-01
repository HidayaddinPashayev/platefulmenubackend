package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Restaurant model stored in Firebase.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {

    private Long id;
    private String name;
    private Long ownerUserId;
    private String ownerEmail;
    private String timezone;
    private String currency;
    private String settingsJson;
}

