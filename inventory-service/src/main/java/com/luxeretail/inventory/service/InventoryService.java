package com.luxeretail.inventory.service;

import com.luxeretail.inventory.dto.InventoryRequest;
import com.luxeretail.inventory.dto.InventoryResponse;
import java.util.List;
import java.util.UUID;

public interface InventoryService {
    InventoryResponse create(InventoryRequest request);
    List<InventoryResponse> findAll();
    InventoryResponse findById(UUID id);
    InventoryResponse update(UUID id, InventoryRequest request);
    void delete(UUID id);
    InventoryResponse reserve(UUID id, int quantity);
    InventoryResponse release(UUID id, int quantity);
}
