package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for verifying Kitchen PIN with branchId in request body.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPinRequestWithBranch {
    @NotNull(message = "Branch ID is required")
    private Long branchId;
    
    @NotBlank(message = "PIN is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN must be exactly 6 numeric digits")
    private String pin;
}

