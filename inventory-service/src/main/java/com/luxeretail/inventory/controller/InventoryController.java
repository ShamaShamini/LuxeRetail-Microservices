
package com.luxeretail.inventory.controller;

import com.luxeretail.inventory.dto.*;
import com.luxeretail.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> create(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<InventoryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public InventoryResponse findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public InventoryResponse update(@PathVariable("id") UUID id, @Valid @RequestBody InventoryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reserve")
    public InventoryResponse reserve(@PathVariable("id") UUID id, @Valid @RequestBody StockReservationRequest request) {
        return service.reserve(id, request.quantity());
    }

    @PostMapping("/{id}/release")
    public InventoryResponse release(@PathVariable("id") UUID id, @Valid @RequestBody StockReservationRequest request) {
        return service.release(id, request.quantity());
    }
}
