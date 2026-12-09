package com.luxeretail.inventory.dto;

import com.luxeretail.inventory.entity.Inventory;
import java.math.BigDecimal;
import java.util.UUID;

public record InventoryResponse(
    UUID id, String sku, String productName, int availableQuantity,
    int reservedQuantity, BigDecimal price
) {
    public static InventoryResponse from(Inventory item) {
        return new InventoryResponse(item.getId(), item.getSku(), item.getProductName(),
            item.getAvailableQuantity(), item.getReservedQuantity(), item.getPrice());
    }
}
