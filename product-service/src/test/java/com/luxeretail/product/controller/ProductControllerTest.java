
package com.luxeretail.product.controller;

import com.luxeretail.product.dto.ProductRequest;
import com.luxeretail.product.entity.Product;
import com.luxeretail.product.service.ProductService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setSku("LUXE-TEST-001");
        product.setName("Test Smartphone");
        product.setDescription("Controller test product");
        product.setPrice(new BigDecimal("950.00"));
        product.setActive(true);

        request = new ProductRequest(
                "LUXE-TEST-001",
                "Test Smartphone",
                "Controller test product",
                new BigDecimal("950.00"),
                true
        );
    }

    @Test
    void createProductSuccessfully() {
        when(productService.createProduct(request)).thenReturn(product);

        Product result = productController.createProduct(request);

        assertNotNull(result);
        assertEquals("LUXE-TEST-001", result.getSku());
        assertEquals("Test Smartphone", result.getName());

        verify(productService).createProduct(request);
    }

    @Test
    void getAllProductsSuccessfully() {
        when(productService.getAllProducts()).thenReturn(List.of(product));

        List<Product> result = productController.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("LUXE-TEST-001", result.get(0).getSku());

        verify(productService).getAllProducts();
    }

    @Test
    void getProductByIdSuccessfully() {
        when(productService.getProductById(1L)).thenReturn(product);

        Product result = productController.getProductById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Test Smartphone", result.getName());

        verify(productService).getProductById(1L);
    }

    @Test
    void updateProductSuccessfully() {
        when(productService.updateProduct(1L, request)).thenReturn(product);

        Product result = productController.updateProduct(1L, request);

        assertNotNull(result);
        assertEquals("LUXE-TEST-001", result.getSku());

        verify(productService).updateProduct(1L, request);
    }

    @Test
    void deleteProductSuccessfully() {
        doNothing().when(productService).deleteProduct(1L);

        assertDoesNotThrow(() -> productController.deleteProduct(1L));

        verify(productService).deleteProduct(1L);
    }
}
