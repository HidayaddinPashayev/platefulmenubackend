package com.Plateful.Plateful.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Table model stored in Firebase.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableEntity {

    private Long id;
    private Long restaurantId;
    private Long branchId; // Branch ID where the table is located
    private String name;
    private Integer tableNumber; // Table number within the branch
    private String qrCode; // Unique QR code for this table (branch_id + table_id)
    private Boolean isActive = true; // Whether the table is active
    private Integer seatCount;
}

