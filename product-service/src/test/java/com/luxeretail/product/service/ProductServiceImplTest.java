
package com.luxeretail.product.service;

import com.luxeretail.product.dto.ProductRequest;
import com.luxeretail.product.entity.Product;
import com.luxeretail.product.exception.DuplicateSkuException;
import com.luxeretail.product.exception.ProductNotFoundException;
import com.luxeretail.product.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductRequest request;
    private Product product;

    @BeforeEach
    void setUp() {
        request = new ProductRequest(
                "LUXE-TEST-001",
                "Test Smartphone",
                "Unit testing product",
                new BigDecimal("950.00"),
                true
        );

        product = new Product();
        product.setId(1L);
        product.setSku("LUXE-TEST-001");
        product.setName("Test Smartphone");
        product.setDescription("Unit testing product");
        product.setPrice(new BigDecimal("950.00"));
        product.setActive(true);
    }

    @Test
    void createProductSuccessfully() {
        when(productRepository.existsBySku("LUXE-TEST-001"))
                .thenReturn(false);
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.createProduct(request);

        assertEquals("LUXE-TEST-001", result.getSku());
        assertEquals("Test Smartphone", result.getName());
        assertEquals(new BigDecimal("950.00"), result.getPrice());
        assertTrue(result.isActive());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProductWithDuplicateSkuThrowsException() {
        when(productRepository.existsBySku("LUXE-TEST-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getAllProductsSuccessfully() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("LUXE-TEST-001", result.get(0).getSku());

        verify(productRepository).findAll();
    }

    @Test
    void getProductByIdSuccessfully() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Smartphone", result.getName());
    }

    @Test
    void getProductByIdWhenMissingThrowsException() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(99L)
        );
    }

    @Test
    void updateProductSuccessfully() {
        ProductRequest updatedRequest = new ProductRequest(
                "LUXE-TEST-002",
                "Updated Smartphone",
                "Updated description",
                new BigDecimal("1200.00"),
                false
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(productRepository.existsBySkuAndIdNot("LUXE-TEST-002", 1L))
                .thenReturn(false);
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateProduct(1L, updatedRequest);

        assertEquals("LUXE-TEST-002", result.getSku());
        assertEquals("Updated Smartphone", result.getName());
        assertEquals(new BigDecimal("1200.00"), result.getPrice());
        assertFalse(result.isActive());
    }

    @Test
    void updateProductWithDuplicateSkuThrowsException() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(productRepository.existsBySkuAndIdNot("LUXE-TEST-001", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.updateProduct(1L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateMissingProductThrowsException() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(99L, request)
        );
    }

    @Test
    void deleteProductSuccessfully() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }

    @Test
    void deleteMissingProductThrowsException() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(99L)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }
}
