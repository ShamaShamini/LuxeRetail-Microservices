package com.luxeretail.flashsale.dto;

import com.luxeretail.flashsale.entity.FlashSaleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record FlashSaleResponse(
        UUID id,
        Long productId,
        String saleName,
        String description,
        BigDecimal discountPercentage,
        Integer totalQuantity,
        Integer soldQuantity,
        Integer remainingQuantity,
        LocalDateTime startTime,
        LocalDateTime endTime,
        FlashSaleStatus status,
        LocalDateTime createdAt
) {
}