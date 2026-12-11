
package com.luxeretail.order.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = new MockHttpServletRequest();
        request.setRequestURI("/api/orders/test");
    }

    @Test
    void notFoundShouldReturn404() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException("Order not found");

        ResponseEntity<ApiError> response =
                handler.notFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().status());
        assertEquals("Not Found", response.getBody().error());
        assertEquals("Order not found", response.getBody().message());
        assertEquals("/api/orders/test", response.getBody().path());
        assertTrue(response.getBody().validationErrors().isEmpty());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void conflictShouldReturn409ForInventoryException() {

        InventoryServiceException exception =
                new InventoryServiceException("Inventory unavailable");

        ResponseEntity<ApiError> response =
                handler.conflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
        assertEquals("Conflict", response.getBody().error());
        assertEquals("Inventory unavailable", response.getBody().message());
        assertEquals("/api/orders/test", response.getBody().path());
    }

    @Test
    void conflictShouldReturn409ForInvalidOrderStateException() {

        InvalidOrderStateException exception =
                new InvalidOrderStateException("Order already cancelled");

        ResponseEntity<ApiError> response =
                handler.conflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().status());
        assertEquals("Order already cancelled", response.getBody().message());
    }

    @Test
    void conflictShouldReturn409ForIllegalStateException() {

        IllegalStateException exception =
                new IllegalStateException("Invalid operation");

        ResponseEntity<ApiError> response =
                handler.conflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Invalid operation", response.getBody().message());
    }

    @Test
    void validationShouldReturn400WithFieldErrors() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        org.springframework.validation.BindingResult bindingResult =
                mock(org.springframework.validation.BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        when(bindingResult.getFieldErrors()).thenReturn(
                java.util.List.of(
                        new org.springframework.validation.FieldError(
                                "orderRequest",
                                "quantity",
                                "must be greater than or equal to 1"
                        ),
                        new org.springframework.validation.FieldError(
                                "orderRequest",
                                "inventoryId",
                                "must not be null"
                        )
                )
        );

        ResponseEntity<ApiError> response =
                handler.validation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
        assertEquals("Bad Request", response.getBody().error());
        assertEquals("Validation failed", response.getBody().message());
        assertEquals("/api/orders/test", response.getBody().path());

        assertEquals(
                "must be greater than or equal to 1",
                response.getBody().validationErrors().get("quantity")
        );

        assertEquals(
                "must not be null",
                response.getBody().validationErrors().get("inventoryId")
        );
    }

    @Test
    void validationShouldReturn400WithEmptyFieldErrors() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        org.springframework.validation.BindingResult bindingResult =
                mock(org.springframework.validation.BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(java.util.List.of());

        ResponseEntity<ApiError> response =
                handler.validation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().validationErrors().isEmpty());
    }

    @Test
    void unexpectedShouldReturn500() {

        Exception exception = new Exception("Internal database details");

        ResponseEntity<ApiError> response =
                handler.unexpected(exception, request);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().status());
        assertEquals("Internal Server Error", response.getBody().error());

        assertEquals(
                "An unexpected error occurred",
                response.getBody().message()
        );

        assertEquals("/api/orders/test", response.getBody().path());
        assertTrue(response.getBody().validationErrors().isEmpty());
    }
}
