package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for verifying Kitchen PIN (KDS login).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPinRequest {
    @NotBlank(message = "PIN is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN must be exactly 6 numeric digits")
    private String pin;
}

