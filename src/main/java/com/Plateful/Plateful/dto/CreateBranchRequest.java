package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBranchRequest {
    @NotBlank
    private String name;
    
    @NotNull
    private Long restaurantId;
    
    private Long adminUserId; // Optional - can be assigned later
}

