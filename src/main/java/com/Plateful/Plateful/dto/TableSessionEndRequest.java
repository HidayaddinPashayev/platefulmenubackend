package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for ending an active table session once payment is complete.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableSessionEndRequest {

    @NotBlank(message = "Session ID is required")
    private String sessionId;

    private Long restaurantId;

    private Long branchId;

    private String closedBy;
}


