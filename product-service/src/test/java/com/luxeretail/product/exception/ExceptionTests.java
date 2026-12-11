
package com.luxeretail.product.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionTests {

    @Test
    void duplicateSkuExceptionStoresMessage() {
        DuplicateSkuException exception =
                new DuplicateSkuException("Duplicate SKU");

        assertEquals("Duplicate SKU", exception.getMessage());
    }

    @Test
    void duplicateSkuExceptionIsRuntimeException() {
        DuplicateSkuException exception =
                new DuplicateSkuException("Duplicate SKU");

        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void productNotFoundExceptionStoresMessage() {
        ProductNotFoundException exception =
                new ProductNotFoundException("Product not found");

        assertEquals("Product not found", exception.getMessage());
    }

    @Test
    void productNotFoundExceptionIsRuntimeException() {
        ProductNotFoundException exception =
                new ProductNotFoundException("Product not found");

        assertInstanceOf(RuntimeException.class, exception);
    }
}
