package com.example.springgraphql.domain.product.service;

import com.example.springgraphql.domain.product.dto.ProductInput;
import com.example.springgraphql.domain.product.entity.Product;
import com.example.springgraphql.domain.review.repository.ReviewRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ProductServiceTest {

    @Autowired
    ProductService productService;

    @Autowired
    ReviewRepository reviewRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void productByCodeReturnsStoredValues() {
        Product product = productService.productByCode(1L);
        assertThat(product.getProductCode()).isEqualTo(1L);
        assertThat(product.getProductName()).isEqualTo("상품명1");
        assertThat(product.getPrice()).isEqualTo(100L);
    }

    @Test
    void productsIncludesNewlyInsertedFreeProduct() {
        assertThat(productService.insertProduct(new ProductInput(null, "무료 상품", 0L))).isTrue();
        entityManager.flush();
        entityManager.clear();

        assertThat(productService.products()).filteredOn(product -> product.getProductName().equals("무료 상품"))
                .singleElement().satisfies(product -> {
                    assertThat(product.getProductCode()).isPositive();
                    assertThat(product.getPrice()).isZero();
                });
    }

    @Test
    void deleteProductCascadesOnlyToItsReviews() {
        assertThat(reviewRepository.findAllByProductCodeOrderByReviewCodeAsc(2L)).hasSize(1);
        assertThat(productService.deleteProduct(2L)).isTrue();
        entityManager.flush();
        entityManager.clear();

        assertThat(productService.productByCode(2L)).isNull();
        assertThat(reviewRepository.findAllByProductCodeOrderByReviewCodeAsc(2L)).isEmpty();
        assertThat(reviewRepository.findAllByProductCodeOrderByReviewCodeAsc(1L)).hasSize(1);
        assertThat(productService.deleteProduct(2L)).isFalse();
    }
}
