package com.luxeretail.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record OrderRequest(
    @NotNull UUID inventoryId,
    @NotNull @Min(1) Integer quantity
) {}
