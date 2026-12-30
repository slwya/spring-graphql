package com.example.springgraphql.domain.product.service;

import com.example.springgraphql.domain.product.dto.ProductInput;
import com.example.springgraphql.domain.product.entity.Product;
import com.example.springgraphql.domain.product.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @CircuitBreaker(name = "circuitBreaker", fallbackMethod = "productFallback")
    public @Nullable Product productByCode(Long productCode) {
        return productRepository.findById(productCode).orElse(null);
    }

    @CircuitBreaker(name = "circuitBreaker", fallbackMethod = "productsFallback")
    public List<Product> products() {
        return productRepository.findAll();
    }

    private @Nullable Product productFallback(Long productCode, Exception exception) {
        log.warn("상품 조회 실패 (productCode={}): {}", productCode, exception.toString());
        return null;
    }

    private List<Product> productsFallback(Exception exception) {
        log.warn("상품 목록 조회 실패: {}", exception.toString());
        return List.of();
    }

    public boolean insertProduct(ProductInput productInput) {
        productRepository.save(new Product(productInput));
        return true;
    }

    public boolean deleteProduct(Long productCode) {
        return productRepository.deleteByProductCode(productCode) > 0;
    }
}
