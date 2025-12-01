package com.Plateful.Plateful.dto;

import lombok.Data;

@Data
public class UpdateRestaurantRequest {
    private String name;
    private String timezone;
    private String currency;
    private String settingsJson;
}

