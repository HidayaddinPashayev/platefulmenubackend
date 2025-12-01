package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for PIN verification response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPinResponseDTO {
    private boolean authorized;
    private String message;
    private Long branchId;
}

