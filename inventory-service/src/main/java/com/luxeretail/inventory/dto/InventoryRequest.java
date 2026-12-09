package com.luxeretail.inventory.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InventoryRequest(
    @NotBlank @Size(max = 80) String sku,
    @NotBlank @Size(max = 160) String productName,
    @NotNull @Min(0) Integer availableQuantity,
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal price
) {}
