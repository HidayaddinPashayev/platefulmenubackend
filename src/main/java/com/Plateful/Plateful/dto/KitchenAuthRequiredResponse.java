package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO indicating that PIN authentication is required to access kitchen orders.
 * Used when the endpoint is accessed without JWT or KDS token.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenAuthRequiredResponse {
    private Boolean requiresPin;
    private String message;
    private Long branchId;
    
    public static KitchenAuthRequiredResponse pinRequired(Long branchId) {
        return new KitchenAuthRequiredResponse(true, "PIN authentication required", branchId);
    }
}

