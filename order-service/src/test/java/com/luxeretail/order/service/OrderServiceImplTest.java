
package com.luxeretail.order.service;

import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.dto.OrderResponse;
import com.luxeretail.order.entity.CustomerOrder;
import com.luxeretail.order.entity.OrderStatus;
import com.luxeretail.order.exception.InvalidOrderStateException;
import com.luxeretail.order.exception.InventoryServiceException;
import com.luxeretail.order.exception.ResourceNotFoundException;
import com.luxeretail.order.repository.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private RestClient.Builder builder;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private OrderServiceImpl service;

    private UUID inventoryId;
    private UUID orderId;

    private InventoryResponse inventoryResponse;

    @BeforeEach
    void setUp() {

        inventoryId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        inventoryResponse = new InventoryResponse(
                inventoryId,
                "LUXE-001",
                "Samsung Galaxy Phone",
                99,
                1,
                new BigDecimal("950.00")
        );

        lenient().when(builder.baseUrl("http://INVENTORY-SERVICE"))
                .thenReturn(builder);

        lenient().when(builder.build())
                .thenReturn(restClient);

        lenient().when(restClient.post())
                .thenReturn(requestBodyUriSpec);

        lenient().when(requestBodyUriSpec.uri(
                anyString(),
                any(Object[].class)
        )).thenReturn(requestBodySpec);

        lenient().when(requestBodySpec.body(any(Object.class)))
                .thenReturn(requestBodySpec);

        lenient().when(requestBodySpec.retrieve())
                .thenReturn(responseSpec);

        service = new OrderServiceImpl(builder, repository);
    }

    // 1. Successful order placement

    @Test
    void placeShouldCreateOrderSuccessfully() {

        OrderRequest request = new OrderRequest(inventoryId, 2);

        when(responseSpec.body(InventoryResponse.class))
                .thenReturn(inventoryResponse);

        when(repository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = service.place(request);

        assertNotNull(response);
        assertEquals(inventoryId, response.inventoryId());
        assertEquals("LUXE-001", response.sku());
        assertEquals(2, response.quantity());
        assertEquals(new BigDecimal("950.00"), response.unitPrice());
        assertEquals(new BigDecimal("1900.00"), response.totalPrice());
        assertEquals(OrderStatus.CONFIRMED, response.status());

        verify(repository).save(any(CustomerOrder.class));
        verify(restClient).post();
    }

    // 2. Inventory reservation failure

    @Test
    void placeShouldThrowExceptionWhenInventoryReservationFails() {

        OrderRequest request = new OrderRequest(inventoryId, 2);

        when(responseSpec.body(InventoryResponse.class))
                .thenThrow(new RestClientException("Inventory unavailable"));

        InventoryServiceException exception = assertThrows(
                InventoryServiceException.class,
                () -> service.place(request)
        );

        assertTrue(exception.getMessage().contains(
                "Inventory service could not reserve stock"
        ));

        verify(repository, never()).save(any(CustomerOrder.class));
    }

    // 3. Order saving failure should trigger stock compensation

    @Test
    void placeShouldReleaseStockWhenSavingOrderFails() {

        OrderRequest request = new OrderRequest(inventoryId, 2);

        when(responseSpec.body(InventoryResponse.class))
                .thenReturn(inventoryResponse);

        when(repository.save(any(CustomerOrder.class)))
                .thenThrow(new IllegalStateException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.place(request)
        );

        assertEquals("Database error", exception.getMessage());

        verify(restClient, times(2)).post();
        verify(repository).save(any(CustomerOrder.class));
    }

    // 4. Find all orders

    @Test
    void findAllShouldReturnAllOrders() {

        CustomerOrder firstOrder = new CustomerOrder(
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00")
        );

        CustomerOrder secondOrder = new CustomerOrder(
                inventoryId,
                "LUXE-002",
                1,
                new BigDecimal("500.00")
        );

        when(repository.findAll())
                .thenReturn(List.of(firstOrder, secondOrder));

        List<OrderResponse> responses = service.findAll();

        assertEquals(2, responses.size());
        assertEquals("LUXE-001", responses.get(0).sku());
        assertEquals("LUXE-002", responses.get(1).sku());

        verify(repository).findAll();
    }

    // 5. Find order by ID

    @Test
    void findByIdShouldReturnOrderWhenFound() {

        CustomerOrder order = new CustomerOrder(
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00")
        );

        when(repository.findById(orderId))
                .thenReturn(Optional.of(order));

        OrderResponse response = service.findById(orderId);

        assertNotNull(response);
        assertEquals("LUXE-001", response.sku());
        assertEquals(2, response.quantity());
        assertEquals(OrderStatus.CONFIRMED, response.status());

        verify(repository).findById(orderId);
    }

    // 6. Find missing order

    @Test
    void findByIdShouldThrowExceptionWhenOrderDoesNotExist() {

        when(repository.findById(orderId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(orderId)
        );

        assertTrue(exception.getMessage().contains("Order not found"));

        verify(repository).findById(orderId);
    }

    // 7. Successful order cancellation

    @Test
    void cancelShouldReleaseStockAndUpdateOrderStatus() {

        CustomerOrder order = new CustomerOrder(
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00")
        );

        when(repository.findById(orderId))
                .thenReturn(Optional.of(order));

        when(repository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(responseSpec.toBodilessEntity())
                .thenReturn(null);

        OrderResponse response = service.cancel(orderId);

        assertNotNull(response);
        assertEquals(OrderStatus.CANCELLED, response.status());

        verify(restClient).post();
        verify(repository).save(order);
    }

    // 8. Reject cancellation of an already cancelled order

    @Test
    void cancelShouldThrowExceptionWhenOrderAlreadyCancelled() {

        CustomerOrder order = new CustomerOrder(
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00")
        );

        order.cancel();

        when(repository.findById(orderId))
                .thenReturn(Optional.of(order));

        InvalidOrderStateException exception = assertThrows(
                InvalidOrderStateException.class,
                () -> service.cancel(orderId)
        );

        assertEquals(
                "Order is already cancelled",
                exception.getMessage()
        );

        verify(restClient, never()).post();
        verify(repository, never()).save(any(CustomerOrder.class));
    }

    // 9. Stock release failure

    @Test
    void cancelShouldThrowExceptionWhenStockReleaseFails() {

        CustomerOrder order = new CustomerOrder(
                inventoryId,
                "LUXE-001",
                2,
                new BigDecimal("950.00")
        );

        when(repository.findById(orderId))
                .thenReturn(Optional.of(order));

        when(responseSpec.toBodilessEntity())
                .thenThrow(new RestClientException("Inventory unavailable"));

        InventoryServiceException exception = assertThrows(
                InventoryServiceException.class,
                () -> service.cancel(orderId)
        );

        assertTrue(exception.getMessage().contains(
                "Inventory service could not release stock"
        ));

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        verify(repository, never()).save(any(CustomerOrder.class));
    }
}
