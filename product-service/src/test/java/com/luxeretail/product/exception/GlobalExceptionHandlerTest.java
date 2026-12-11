

package com.luxeretail.product.exception;

import com.luxeretail.product.dto.ProductRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleNotFoundReturns404() {
        ProductNotFoundException exception =
                new ProductNotFoundException("Product not found");

        ResponseEntity<Map<String, String>> response =
                handler.handleNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Product not found", response.getBody().get("error"));
    }

    @Test
    void handleDuplicateSkuReturns409() {
        DuplicateSkuException exception =
                new DuplicateSkuException("Duplicate SKU");

        ResponseEntity<Map<String, String>> response =
                handler.handleDuplicateSku(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Duplicate SKU", response.getBody().get("error"));
    }

    @Test
    void handleValidationReturns400WithFieldErrors() {
        ProductRequest target = new ProductRequest(
                "LUXE-TEST-001",
                "Test Product",
                "Description",
                new BigDecimal("100.00"),
                true
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(target, "productRequest");

        bindingResult.rejectValue(
                "sku",
                "NotBlank",
                "SKU is required"
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, String>> response =
                handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("SKU is required", response.getBody().get("sku"));
    }

    @Test
    void handleDatabaseConflictReturns409() {
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Database constraint");

        ResponseEntity<Map<String, String>> response =
                handler.handleDatabaseConflict(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "A database constraint was violated.",
                response.getBody().get("error")
        );
    }
}
