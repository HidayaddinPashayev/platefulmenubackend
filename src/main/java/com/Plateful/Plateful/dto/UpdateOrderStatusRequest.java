package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating order status
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ORDERED|PREPARING|PREPARED_WAITING|SERVED|COMPLETED|CANCELLED",
             message = "Invalid status. Must be one of: ORDERED, PREPARING, PREPARED_WAITING, SERVED, COMPLETED, CANCELLED")
    private String status;
    
    private String notes; // Optional notes about the status change
}

