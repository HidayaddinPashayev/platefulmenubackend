package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponseDTO {
    private String id;
    private Long branchId;
    private Long tableId;
    private Long restaurantId;
    private Boolean active;
    private Instant startedAt;
    private Instant closedAt;

    /**
     * Identifier of the guest that currently owns the active session.
     */
    private String sessionOwnerId;

    /**
     * Indicates whether the caller that triggered the response is the active
     * session owner.
     */
    private Boolean owner;
}
