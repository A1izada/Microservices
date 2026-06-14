package org.example.inventoryservice.service;

import org.example.inventoryservice.entity.Product;
import org.example.inventoryservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Məhsul tapılmadı!"));
    }

    @Transactional
    public void reduceQuantity(Long id, int quantity) {
        Product product = getById(id);


        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Stok kifayət etmir!");
        }


        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);
    }
}

