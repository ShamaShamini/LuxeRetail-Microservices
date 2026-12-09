package com.luxeretail.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryResponse(
    UUID id, String sku, String productName, int availableQuantity,
    int reservedQuantity, BigDecimal price
) {}
