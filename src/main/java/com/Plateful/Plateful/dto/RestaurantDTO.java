package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDTO {
    private Long id;
    private String name;
    private Long ownerSuperAdminId;
    private String timezone;
    private String currency;
    private String settingsJson;
}

