package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for table representation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableDTO {

    private Long id;
    private Long restaurantId;
    private Long branchId;
    private String name;
    private Integer tableNumber;
    private String qrCode;
    private Boolean active;
    private Integer seatCount;
}

