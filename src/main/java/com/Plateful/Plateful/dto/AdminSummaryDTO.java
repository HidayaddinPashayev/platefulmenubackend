package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminSummaryDTO {
    private Long adminUserId;
    private String username;
    private String email;
    private String role;
    private Long restaurantId;
    private Long branchId;
}

