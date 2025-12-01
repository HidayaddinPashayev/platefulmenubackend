package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for KDS authentication status check.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KdsAuthStatusDTO {
    private boolean authorized;
    private Long branchId;
}

