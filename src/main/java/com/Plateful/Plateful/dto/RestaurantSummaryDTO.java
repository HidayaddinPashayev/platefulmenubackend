package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantSummaryDTO {
    private Long restaurantId;
    private String name;
    private Long ownerUserId;
    private String ownerEmail;
    private String timezone;
    private String currency;
    private String settingsJson;
}

