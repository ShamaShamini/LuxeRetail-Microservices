
package com.luxeretail.order.controller;

import com.luxeretail.order.dto.*;
import com.luxeretail.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.place(request));
    }

    @GetMapping
    public List<OrderResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable("id") UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable("id") UUID id) {
        return service.cancel(id);
    }
}
