
package com.luxeretail.payment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxeretail.payment.dto.PaymentRequest;
import com.luxeretail.payment.entity.Payment;
import com.luxeretail.payment.entity.PaymentStatus;
import com.luxeretail.payment.service.PaymentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private UUID orderId;
    private UUID paymentId;
    private Payment payment;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(paymentController)
                .build();

        objectMapper = new ObjectMapper();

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
    void processPaymentShouldReturnCreated() throws Exception {
        PaymentRequest request = new PaymentRequest(
                orderId,
                new BigDecimal("999.00"),
                "CREDIT_CARD"
        );

        when(paymentService.processPayment(any(PaymentRequest.class)))
                .thenReturn(payment);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(orderId.toString()))
                .andExpect(jsonPath("$.amount").value(999.00))
                .andExpect(jsonPath("$.paymentMethod").value("CREDIT_CARD"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.transactionReference")
                        .value("TXN-TEST-123"));

        verify(paymentService).processPayment(any(PaymentRequest.class));
    }

    @Test
    void getAllPaymentsShouldReturnPaymentList() throws Exception {
        when(paymentService.getAllPayments())
                .thenReturn(List.of(payment));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").value(orderId.toString()))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));

        verify(paymentService).getAllPayments();
    }

    @Test
    void getPaymentByIdShouldReturnPayment() throws Exception {
        when(paymentService.getPaymentById(paymentId))
                .thenReturn(payment);

        mockMvc.perform(get("/api/payments/{id}", paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId.toString()))
                .andExpect(jsonPath("$.amount").value(999.00))
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(paymentService).getPaymentById(paymentId);
    }

    @Test
    void getPaymentsByOrderIdShouldReturnMatchingPayments()
            throws Exception {

        when(paymentService.getPaymentsByOrderId(orderId))
                .thenReturn(List.of(payment));

        mockMvc.perform(get("/api/payments/order/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").value(orderId.toString()));

        verify(paymentService).getPaymentsByOrderId(orderId);
    }

    @Test
    void refundPaymentShouldReturnRefundedPayment() throws Exception {
        payment.setStatus(PaymentStatus.REFUNDED);

        when(paymentService.refundPayment(paymentId))
                .thenReturn(payment);

        mockMvc.perform(put("/api/payments/{id}/refund", paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));

        verify(paymentService).refundPayment(paymentId);
    }
}
