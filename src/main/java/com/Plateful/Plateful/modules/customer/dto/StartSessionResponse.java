package com.Plateful.Plateful.modules.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response returned when a guest session is started.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartSessionResponse {
    private String guestSessionId;
    private Long restaurantId;
}

