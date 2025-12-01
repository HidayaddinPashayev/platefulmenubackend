package com.Plateful.Plateful.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for payment response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    private Long orderId;
    private String paymentMethod;
    private Long amountPaidCents;
    private Long orderTotalCents;
    private Long changeCents; // If cash payment and amount > total
    private String transactionId;
    private String status; // SUCCESS, FAILED, PENDING
    private Instant paidAt;
    private OrderResponseDTO order; // Updated order with COMPLETED status
}

