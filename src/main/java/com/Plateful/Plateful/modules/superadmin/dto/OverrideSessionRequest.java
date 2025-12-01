package com.Plateful.Plateful.modules.superadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OverrideSessionRequest(
        @NotNull Long restaurantId,
        @NotNull Long branchId,
        @NotBlank String reason) {
}
