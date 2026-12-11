package com.luxeretail.flashsale.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlashSaleRequest(

        @NotNull(message = "Product ID is required")
        @Positive(message = "Product ID must be positive")
        Long productId,

        @NotBlank(message = "Sale name is required")
        @Size(max = 150, message = "Sale name cannot exceed 150 characters")
        String saleName,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Discount percentage is required")
        @DecimalMin(value = "0.01", message = "Discount must be greater than zero")
        @DecimalMax(value = "100.00", message = "Discount cannot exceed 100 percent")
        BigDecimal discountPercentage,

        @NotNull(message = "Total quantity is required")
        @Positive(message = "Total quantity must be positive")
        Integer totalQuantity,

        @NotNull(message = "Start time is required")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        LocalDateTime endTime

) {
}