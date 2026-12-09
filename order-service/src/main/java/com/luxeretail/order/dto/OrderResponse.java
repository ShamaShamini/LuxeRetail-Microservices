package com.luxeretail.order.dto;

import com.luxeretail.order.entity.CustomerOrder;
import com.luxeretail.order.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
    UUID id, UUID inventoryId, String sku, int quantity,
    BigDecimal unitPrice, BigDecimal totalPrice, OrderStatus status, Instant createdAt
) {
    public static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getInventoryId(), order.getSku(),
            order.getQuantity(), order.getUnitPrice(), order.getTotalPrice(),
            order.getStatus(), order.getCreatedAt());
    }
}
