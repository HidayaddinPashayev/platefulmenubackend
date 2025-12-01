package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableSummaryDTO {
    private Long tableId;
    private Long restaurantId;
    private Long branchId;
    private String name;
    private Integer tableNumber;
    private Integer seatCount;
    private Boolean active;
}

