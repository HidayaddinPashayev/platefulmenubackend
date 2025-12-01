package com.Plateful.Plateful.modules.payment.application;

import com.Plateful.Plateful.dto.PaymentRequest;
import com.Plateful.Plateful.dto.PaymentResponse;

public interface PaymentApplicationService {
    PaymentResponse processPayment(PaymentRequest request);
}

