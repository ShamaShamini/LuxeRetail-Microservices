
package com.luxeretail.payment.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void shouldSetAndGetAllPaymentFields() {
        UUID orderId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("1250.50");

        Payment payment = new Payment();

        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setPaymentMethod("CREDIT_CARD");
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("TXN-TEST-001");

        assertEquals(orderId, payment.getOrderId());
        assertEquals(amount, payment.getAmount());
        assertEquals("CREDIT_CARD", payment.getPaymentMethod());
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        assertEquals("TXN-TEST-001", payment.getTransactionReference());
    }

    @Test
    void onCreateShouldSetCreatedAt() {
        Payment payment = new Payment();

        assertNull(payment.getCreatedAt());

        payment.onCreate();

        assertNotNull(payment.getCreatedAt());
        assertTrue(
                !payment.getCreatedAt().isAfter(LocalDateTime.now())
        );
    }

    @Test
    void onCreateShouldSetCurrentCreationTime() {
        Payment payment = new Payment();

        LocalDateTime before = LocalDateTime.now();

        payment.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertFalse(payment.getCreatedAt().isBefore(before));
        assertFalse(payment.getCreatedAt().isAfter(after));
    }

    @Test
    void shouldInitiallyHaveNullId() {
        Payment payment = new Payment();

        assertNull(payment.getId());
    }

    @Test
    void shouldAllowDifferentPaymentStatuses() {
        Payment payment = new Payment();

        for (PaymentStatus status : PaymentStatus.values()) {
            payment.setStatus(status);

            assertEquals(status, payment.getStatus());
        }
    }
}
