package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload used when Superadmin or branch managers need to force-close a session.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosSessionOverrideRequest {

    @NotBlank(message = "Session ID is required")
    private String sessionId;

    private Long branchId;

    private String reason;
}


