package com.Plateful.Plateful.modules.dev.dto;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for Dev Mode mock order creation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DevOrderMockResponse {
    private String message;
    private OrderResponseDTO order;
    private String devToken; // Optional token for testing this order
}

