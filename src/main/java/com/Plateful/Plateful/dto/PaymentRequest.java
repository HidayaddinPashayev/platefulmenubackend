package com.Plateful.Plateful.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for processing payment for an order
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    
    @NotNull(message = "Order ID is required")
    private Long orderId;
    
    @NotBlank(message = "Payment method is required")
    private String paymentMethod; // CASH, CARD, MOBILE_PAYMENT, etc.
    
    private Long amountPaidCents; // Optional - if not provided, uses order total
    
    private String transactionId; // Optional - external payment gateway transaction ID
    
    private String notes; // Optional payment notes
}

