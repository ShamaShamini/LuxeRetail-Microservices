package com.luxeretail.inventory.service;

import com.luxeretail.inventory.dto.*;
import com.luxeretail.inventory.entity.Inventory;
import com.luxeretail.inventory.exception.*;
import com.luxeretail.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {
    private final InventoryRepository repository;

    public InventoryServiceImpl(InventoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public InventoryResponse create(InventoryRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        }
        Inventory item = new Inventory(request.sku(), request.productName(),
            request.availableQuantity(), request.price());
        return InventoryResponse.from(repository.save(item));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> findAll() {
        return repository.findAll().stream().map(InventoryResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse findById(UUID id) {
        return InventoryResponse.from(getItem(id));
    }

    @Override
    public InventoryResponse update(UUID id, InventoryRequest request) {
        Inventory item = getItem(id);
        repository.findBySku(request.sku()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("SKU already exists: " + request.sku());
            }
        });
        item.update(request.productName(), request.availableQuantity(), request.price());
        return InventoryResponse.from(repository.save(item));
    }

    @Override
    public void delete(UUID id) {
        Inventory item = getItem(id);
        if (item.getReservedQuantity() > 0) {
            throw new IllegalStateException("Cannot delete inventory with reserved stock");
        }
        repository.delete(item);
    }

    @Override
    public InventoryResponse reserve(UUID id, int quantity) {
        Inventory item = getItem(id);
        try {
            item.reserve(quantity);
        } catch (IllegalStateException ex) {
            throw new InsufficientStockException(ex.getMessage());
        }
        return InventoryResponse.from(repository.save(item));
    }

    @Override
    public InventoryResponse release(UUID id, int quantity) {
        Inventory item = getItem(id);
        item.release(quantity);
        return InventoryResponse.from(repository.save(item));
    }

    private Inventory getItem(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Inventory not found: " + id));
    }
}
