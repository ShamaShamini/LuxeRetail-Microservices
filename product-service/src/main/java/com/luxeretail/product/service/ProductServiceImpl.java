
package com.luxeretail.product.service;

import com.luxeretail.product.dto.ProductRequest;
import com.luxeretail.product.entity.Product;
import com.luxeretail.product.exception.DuplicateSkuException;
import com.luxeretail.product.exception.ProductNotFoundException;
import com.luxeretail.product.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateSkuException(
                    "Product with SKU " + request.getSku() + " already exists"
            );
        }

        Product product = new Product();
        copyRequestToProduct(request, product);

        return productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id
                ));
    }

    @Override
    public Product updateProduct(Long id, ProductRequest request) {

        Product product = getProductById(id);

        if (productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new DuplicateSkuException(
                    "Another product already uses SKU " + request.getSku()
            );
        }

        copyRequestToProduct(request, product);

        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = getProductById(id);
        productRepository.delete(product);
    }

    private void copyRequestToProduct(
            ProductRequest request,
            Product product
    ) {
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setActive(request.isActive());
    }
}
