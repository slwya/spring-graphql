package com.example.springgraphql.domain.product.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProductCircuitBreakerTest {
    @Autowired
    private ProductService service;

    @Autowired
    private CircuitBreakerRegistry registry;

    @Test
    void productQueriesFallBackWhenCircuitIsOpen() {
        CircuitBreaker breaker = registry.circuitBreaker("circuitBreaker");
        try {
            assertThat(service.products()).isNotEmpty();
            assertThat(service.productByCode(1L)).isNotNull();

            breaker.transitionToForcedOpenState();
            assertThat(service.products()).isEmpty();
            assertThat(service.productByCode(1L)).isNull();
        } finally {
            breaker.reset();
        }
    }
}
