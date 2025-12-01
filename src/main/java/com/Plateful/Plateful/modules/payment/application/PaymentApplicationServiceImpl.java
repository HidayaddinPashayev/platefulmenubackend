package com.Plateful.Plateful.modules.payment.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.dto.PaymentRequest;
import com.Plateful.Plateful.dto.PaymentResponse;
import com.Plateful.Plateful.dto.UpdateOrderStatusRequest;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentApplicationServiceImpl implements PaymentApplicationService {

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        // Get order to verify it exists and get total
        OrderResponseDTO order = orderApplicationService.getOrderById(request.getOrderId(), null);

        if (order == null) {
            throw new ResourceNotFoundException("Order not found with ID: " + request.getOrderId());
        }

        // Verify order is in SERVED status (ready for payment)
        if (!"SERVED".equals(order.getStatus())) {
            throw new BadRequestException(
                    "Order must be in SERVED status before payment. Current status: " + order.getStatus());
        }

        // Calculate payment details
        Long orderTotal = order.getTotalCents() != null ? order.getTotalCents() : 0L;
        Long amountPaid = request.getAmountPaidCents() != null ? request.getAmountPaidCents() : orderTotal;

        if (amountPaid < orderTotal) {
            throw new BadRequestException(
                    "Payment amount (" + amountPaid + " cents) is less than order total (" + orderTotal + " cents)");
        }

        Long changeCents = amountPaid - orderTotal;

        // Update order status to COMPLETED
        UpdateOrderStatusRequest statusRequest = new UpdateOrderStatusRequest();
        statusRequest.setStatus(OrderStatus.COMPLETED.name());
        statusRequest.setNotes("Payment processed via " + request.getPaymentMethod() +
                (request.getNotes() != null ? ". " + request.getNotes() : ""));

        OrderResponseDTO completedOrder = orderApplicationService.updateOrderStatus(request.getOrderId(),
                statusRequest);

        // Build payment response
        PaymentResponse response = new PaymentResponse();
        response.setOrderId(request.getOrderId());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setAmountPaidCents(amountPaid);
        response.setOrderTotalCents(orderTotal);
        response.setChangeCents(changeCents);
        response.setTransactionId(request.getTransactionId());
        response.setStatus("SUCCESS");
        response.setPaidAt(Instant.now());
        response.setOrder(completedOrder);

        return response;
    }
}
