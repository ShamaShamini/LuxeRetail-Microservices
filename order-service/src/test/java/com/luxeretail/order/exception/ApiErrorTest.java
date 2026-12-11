
package com.luxeretail.order.exception;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiErrorTest {

    @Test
    void constructorShouldStoreAllFields() {

        Instant timestamp = Instant.parse("2026-12-11T10:00:00Z");

        Map<String, String> errors = Map.of(
                "quantity", "must be greater than zero"
        );

        ApiError apiError = new ApiError(
                timestamp,
                400,
                "Bad Request",
                "Validation failed",
                "/api/orders",
                errors
        );

        assertEquals(timestamp, apiError.timestamp());
        assertEquals(400, apiError.status());
        assertEquals("Bad Request", apiError.error());
        assertEquals("Validation failed", apiError.message());
        assertEquals("/api/orders", apiError.path());
        assertEquals(errors, apiError.validationErrors());
    }

    @Test
    void constructorShouldAllowEmptyValidationErrors() {

        Instant timestamp = Instant.now();

        ApiError apiError = new ApiError(
                timestamp,
                404,
                "Not Found",
                "Order not found",
                "/api/orders/123",
                Map.of()
        );

        assertEquals(404, apiError.status());
        assertTrue(apiError.validationErrors().isEmpty());
    }
}
