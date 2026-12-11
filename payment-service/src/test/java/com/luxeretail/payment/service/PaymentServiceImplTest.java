
package com.luxeretail.payment.service;

import com.luxeretail.payment.dto.PaymentRequest;
import com.luxeretail.payment.entity.Payment;
import com.luxeretail.payment.entity.PaymentStatus;
import com.luxeretail.payment.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private UUID orderId;
    private UUID paymentId;
    private Payment payment;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        paymentId = UUID.randomUUID();

        payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(new BigDecimal("999.00"));
        payment.setPaymentMethod("CREDIT_CARD");
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("TXN-TEST-123");
    }

    @Test
    void processPaymentShouldCreateSuccessfulPayment() {
        PaymentRequest request = new PaymentRequest(
                orderId,
                new BigDecimal("999.00"),
                "CREDIT_CARD"
        );

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(orderId, result.getOrderId());
        assertEquals(new BigDecimal("999.00"), result.getAmount());
        assertEquals("CREDIT_CARD", result.getPaymentMethod());
        assertEquals(PaymentStatus.SUCCESS, result.getStatus());
        assertNotNull(result.getTransactionReference());
        assertTrue(result.getTransactionReference().startsWith("TXN-"));

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void getAllPaymentsShouldReturnAllPayments() {
        List<Payment> payments = List.of(payment);

        when(paymentRepository.findAll()).thenReturn(payments);

        List<Payment> result = paymentService.getAllPayments();

        assertEquals(1, result.size());
        assertSame(payment, result.get(0));

        verify(paymentRepository).findAll();
    }

    @Test
    void getPaymentByIdShouldReturnPaymentWhenFound() {
        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentById(paymentId);

        assertSame(payment, result);

        verify(paymentRepository).findById(paymentId);
    }

    @Test
    void getPaymentByIdShouldThrowExceptionWhenNotFound() {
        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> paymentService.getPaymentById(paymentId)
        );

        assertEquals(
                "Payment not found: " + paymentId,
                exception.getMessage()
        );

        verify(paymentRepository).findById(paymentId);
    }

    @Test
    void getPaymentsByOrderIdShouldReturnMatchingPayments() {
        List<Payment> payments = List.of(payment);

        when(paymentRepository.findByOrderId(orderId))
                .thenReturn(payments);

        List<Payment> result =
                paymentService.getPaymentsByOrderId(orderId);

        assertEquals(1, result.size());
        assertSame(payment, result.get(0));

        verify(paymentRepository).findByOrderId(orderId);
    }

    @Test
    void refundPaymentShouldRefundSuccessfulPayment() {
        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        when(paymentRepository.save(payment))
                .thenReturn(payment);

        Payment result = paymentService.refundPayment(paymentId);

        assertEquals(PaymentStatus.REFUNDED, result.getStatus());

        verify(paymentRepository).findById(paymentId);
        verify(paymentRepository).save(payment);
    }

    @Test
    void refundPaymentShouldRejectNonSuccessfulPayment() {
        payment.setStatus(PaymentStatus.REFUNDED);

        when(paymentRepository.findById(paymentId))
                .thenReturn(Optional.of(payment));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> paymentService.refundPayment(paymentId)
        );

        assertEquals(
                "Only successful payments can be refunded",
                exception.getMessage()
        );

        verify(paymentRepository).findById(paymentId);
        verify(paymentRepository, never()).save(any(Payment.class));
    }
}
