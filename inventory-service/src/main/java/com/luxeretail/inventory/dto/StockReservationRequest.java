package com.luxeretail.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockReservationRequest(@NotNull @Min(1) Integer quantity) {}
