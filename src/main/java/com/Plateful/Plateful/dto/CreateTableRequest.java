package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new table
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTableRequest {

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    @NotBlank(message = "Table name is required")
    private String name;

    @Positive(message = "Seat count must be positive")
    private Integer seatCount;

    private Integer tableNumber; // Optional - will be auto-generated if not provided
}
