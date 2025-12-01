package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLogResponseDTO {
    private Long id;
    private Long orderId;
    private String changedBy;
    private String previousStatus;
    private String newStatus;
    private Instant timestamp;
    private String notes;
}
