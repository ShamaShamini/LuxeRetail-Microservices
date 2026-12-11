
package com.luxeretail.order.controller;

import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.dto.OrderResponse;
import com.luxeretail.order.entity.OrderStatus;
import com.luxeretail.order.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService service;

    private MockMvc mockMvc;

    private UUID inventoryId;
    private UUID orderId;

    @BeforeEach
    void setUp() {

        inventoryId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderController(service))
                .build();
    }

    private OrderResponse createResponse() {

        return new OrderResponse(
                orderId,
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00"),
                new BigDecimal("1900.00"),
                OrderStatus.CONFIRMED,
                Instant.parse("2026-12-11T10:00:00Z")
        );
    }

    // 1. Place an order successfully

    @Test
    void placeShouldReturnCreatedResponse() throws Exception {

        OrderRequest request = new OrderRequest(inventoryId, 2);

        when(service.place(any(OrderRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "inventoryId": "%s",
                                    "quantity": 2
                                }
                                """.formatted(inventoryId)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("LUXE-001")
                ));

        verify(service).place(any(OrderRequest.class));
    }

    // 2. Retrieve all orders

    @Test
    void findAllShouldReturnAllOrders() throws Exception {

        when(service.findAll())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("LUXE-001")
                ));

        verify(service).findAll();
    }

    // 3. Retrieve an empty order list

    @Test
    void findAllShouldReturnEmptyListWhenNoOrdersExist()
            throws Exception {

        when(service.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(service).findAll();
    }

    // 4. Retrieve an order by ID

    @Test
    void findByIdShouldReturnOrder() throws Exception {

        when(service.findById(orderId))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("LUXE-001")
                ));

        verify(service).findById(orderId);
    }

    // 5. Cancel an order

    @Test
    void cancelShouldReturnCancelledOrder() throws Exception {

        OrderResponse cancelledResponse = new OrderResponse(
                orderId,
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00"),
                new BigDecimal("1900.00"),
                OrderStatus.CANCELLED,
                Instant.parse("2026-12-11T10:00:00Z")
        );

        when(service.cancel(orderId))
                .thenReturn(cancelledResponse);

        mockMvc.perform(put("/api/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("CANCELLED")
                ));

        verify(service).cancel(orderId);
    }
}
