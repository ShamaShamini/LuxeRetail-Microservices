package com.luxeretail.flashsale.service;

import com.luxeretail.flashsale.dto.FlashSaleRequest;
import com.luxeretail.flashsale.dto.FlashSaleResponse;

import java.util.List;
import java.util.UUID;

public interface FlashSaleService {

    FlashSaleResponse createFlashSale(FlashSaleRequest request);

    List<FlashSaleResponse> getAllFlashSales();

    FlashSaleResponse getFlashSaleById(UUID id);

    List<FlashSaleResponse> getActiveFlashSales();

    FlashSaleResponse reserveFlashSaleUnit(UUID id);

    FlashSaleResponse cancelFlashSale(UUID id);
}