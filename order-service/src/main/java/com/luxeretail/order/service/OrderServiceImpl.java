
package com.luxeretail.order.service;

import com.luxeretail.order.dto.*;
import com.luxeretail.order.entity.*;
import com.luxeretail.order.exception.*;
import com.luxeretail.order.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repository;
    private final RestClient restClient;

    public OrderServiceImpl(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            OrderRepository repository) {

        this.restClient = builder
                .baseUrl("http://INVENTORY-SERVICE")
                .build();

        this.repository = repository;
    }

    @Override
    public OrderResponse place(OrderRequest request) {

        InventoryResponse inventory =
                reserveStock(request.inventoryId(), request.quantity());

        try {
            CustomerOrder order = new CustomerOrder(
                    inventory.id(),
                    inventory.sku(),
                    request.quantity(),
                    inventory.price()
            );

            return OrderResponse.from(repository.save(order));

        } catch (RuntimeException ex) {
            // Best-effort compensation if saving the order fails.
            releaseStock(inventory.id(), request.quantity());
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {
        return OrderResponse.from(getOrder(id));
    }

    @Override
    public OrderResponse cancel(UUID id) {

        CustomerOrder order = getOrder(id);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(
                    "Order is already cancelled"
            );
        }

        releaseStock(order.getInventoryId(), order.getQuantity());

        order.cancel();

        return OrderResponse.from(repository.save(order));
    }

    private InventoryResponse reserveStock(UUID inventoryId, int quantity) {

        try {
            return restClient.post()
                    .uri("/api/inventory/{id}/reserve", inventoryId)
                    .body(new StockReservationRequest(quantity))
                    .retrieve()
                    .body(InventoryResponse.class);

        } catch (RestClientException ex) {
            throw new InventoryServiceException(
                    "Inventory service could not reserve stock: "
                            + ex.getMessage()
            );
        }
    }

    private void releaseStock(UUID inventoryId, int quantity) {

        try {
            restClient.post()
                    .uri("/api/inventory/{id}/release", inventoryId)
                    .body(new StockReservationRequest(quantity))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new InventoryServiceException(
                    "Inventory service could not release stock: "
                            + ex.getMessage()
            );
        }
    }

    private CustomerOrder getOrder(UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found: " + id
                        )
                );
    }
}
