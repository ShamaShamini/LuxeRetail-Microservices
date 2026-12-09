package com.luxeretail.order.service;

import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.dto.OrderResponse;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse place(OrderRequest request);
    List<OrderResponse> findAll();
    OrderResponse findById(UUID id);
    OrderResponse cancel(UUID id);
}
