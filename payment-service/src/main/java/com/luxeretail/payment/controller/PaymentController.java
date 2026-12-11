
package com.luxeretail.payment.controller;

import com.luxeretail.payment.dto.PaymentRequest;
import com.luxeretail.payment.entity.Payment;
import com.luxeretail.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment processPayment(
            @Valid @RequestBody PaymentRequest request) {
        return paymentService.processPayment(request);
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable("id") UUID id) {
        return paymentService.getPaymentById(id);
    }

    @GetMapping("/order/{orderId}")
    public List<Payment> getPaymentsByOrderId(
            @PathVariable("orderId") UUID orderId) {
        return paymentService.getPaymentsByOrderId(orderId);
    }

    @PutMapping("/{id}/refund")
    public Payment refundPayment(@PathVariable("id") UUID id) {
        return paymentService.refundPayment(id);
    }
}
