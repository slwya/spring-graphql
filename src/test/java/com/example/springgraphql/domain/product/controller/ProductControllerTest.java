package com.example.springgraphql.domain.product.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureGraphQlTester
@Transactional
class ProductControllerTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Test
    void productByCodeReturnsRequestedProduct() {
        graphQlTester.document("{ productByCode(productCode: 1) { productCode productName price } }")
                .execute()
                .path("productByCode").matchesJsonStrictly("""
                        {"productCode": 1, "productName": "상품명1", "price": 100}
                        """);
    }

    @Test
    void productsIncludesSeededProducts() {
        graphQlTester.document("{ products { productCode } }")
                .execute()
                .path("products[*].productCode").entityList(Long.class)
                .hasSize(8).contains(1L, 8L);
    }

    @Test
    void insertProductPreservesPriceBeyondIntegerRange() {
        graphQlTester.document("""
                        mutation {
                            insertProduct(input: {productName: "고가 상품", price: 3000000000})
                        }
                        """)
                .execute()
                .path("insertProduct").entity(Boolean.class).isEqualTo(true);

        graphQlTester.document("{ products { price } }")
                .execute()
                .path("products[*].price").entityList(Long.class).contains(3_000_000_000L);
    }

    @Test
    void insertProductRejectsNegativePrice() {
        graphQlTester.document("""
                        mutation {
                            insertProduct(input: {productName: "잘못된 가격", price: -1})
                        }
                        """)
                .execute()
                .errors().expect(error -> error.getErrorType() == ErrorType.BAD_REQUEST
                        && error.getPath().equals("insertProduct"))
                .verify()
                .path("insertProduct").valueIsNull();
    }

    @Test
    void deleteProductRemovesRequestedProduct() {
        graphQlTester.document("mutation { deleteProduct(productCode: 1) }")
                .execute()
                .path("deleteProduct").entity(Boolean.class).isEqualTo(true);

        graphQlTester.document("{ productByCode(productCode: 1) { productCode } }")
                .execute()
                .path("productByCode").valueIsNull();
    }
}
