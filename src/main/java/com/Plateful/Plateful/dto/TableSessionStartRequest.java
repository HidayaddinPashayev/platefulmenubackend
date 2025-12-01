package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload sent when a guest chooses to become the ordering owner for a table.
 * The {@code sessionOwnerId} is optional; when omitted the backend will generate
 * a temporary token that the client must subsequently persist in local storage.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableSessionStartRequest {

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    /**
     * Optional identifier representing the guest attempting to take ownership of the session.
     */
    private String sessionOwnerId;
}


