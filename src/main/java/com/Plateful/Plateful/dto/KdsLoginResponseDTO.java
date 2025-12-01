package com.Plateful.Plateful.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for KDS login response (PIN verification success).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KdsLoginResponseDTO {
    private Long branchId;
    @JsonIgnore
    private String kdsToken; // Secure token for server-side cookie issuance only
    private Instant expiresAt; // Session expiry timestamp
}

