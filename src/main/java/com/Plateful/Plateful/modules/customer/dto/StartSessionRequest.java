package com.Plateful.Plateful.modules.customer.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO sent by the customer frontend to start a table session via QR flow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartSessionRequest {

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    @NotNull(message = "Table ID is required")
    private Long tableId;
}

