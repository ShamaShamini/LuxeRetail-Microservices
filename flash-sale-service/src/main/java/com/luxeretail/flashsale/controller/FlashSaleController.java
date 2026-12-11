
package com.luxeretail.flashsale.controller;

import com.luxeretail.flashsale.dto.FlashSaleRequest;
import com.luxeretail.flashsale.dto.FlashSaleResponse;
import com.luxeretail.flashsale.service.FlashSaleService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/flash-sales")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    public FlashSaleController(FlashSaleService flashSaleService) {
        this.flashSaleService = flashSaleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlashSaleResponse createFlashSale(
            @Valid @RequestBody FlashSaleRequest request) {

        return flashSaleService.createFlashSale(request);
    }

    @GetMapping
    public List<FlashSaleResponse> getAllFlashSales() {

        return flashSaleService.getAllFlashSales();
    }

    @GetMapping("/{id}")
    public FlashSaleResponse getFlashSaleById(
            @PathVariable("id") UUID id) {

        return flashSaleService.getFlashSaleById(id);
    }

    @GetMapping("/active")
    public List<FlashSaleResponse> getActiveFlashSales() {

        return flashSaleService.getActiveFlashSales();
    }

    @PostMapping("/{id}/reserve")
    public FlashSaleResponse reserveFlashSaleUnit(
            @PathVariable("id") UUID id) {

        return flashSaleService.reserveFlashSaleUnit(id);
    }

    @PutMapping("/{id}/cancel")
    public FlashSaleResponse cancelFlashSale(
            @PathVariable("id") UUID id) {

        return flashSaleService.cancelFlashSale(id);
    }
}
