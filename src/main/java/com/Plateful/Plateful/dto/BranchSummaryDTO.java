package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchSummaryDTO {
    private Long branchId;
    private String name;
    private Long restaurantId;
    private Long adminUserId;
}

