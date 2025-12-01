package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionRequestDTO {
    @NotNull(message = "Branch ID is required")
    private Long branchId;

    @NotNull(message = "Table ID is required")
    private Long tableId;

    /**
     * Optional client-provided identifier that allows a guest to reclaim ownership
     * of an existing dining session. If absent when a new session is created,
     * the backend will generate a temporary owner token.
     */
    private String sessionOwnerId;
}

