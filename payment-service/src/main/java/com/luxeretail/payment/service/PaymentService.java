
package com.luxeretail.payment.service;

import com.luxeretail.payment.dto.PaymentRequest;
import com.luxeretail.payment.entity.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentService {

    Payment processPayment(PaymentRequest request);

    List<Payment> getAllPayments();

    Payment getPaymentById(UUID id);

    List<Payment> getPaymentsByOrderId(UUID orderId);

    Payment refundPayment(UUID id);
}
