package com.example.springgraphql.domain.product.controller;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureGraphQlTester
class ProductReviewQueryCountTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    private long statementCount() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics().getPrepareStatementCount();
    }

    @Test
    void skipsReviewQueryWhenNotSelected() {
        long before = statementCount();

        graphQlTester.document("{ products { productCode } }")
                .execute()
                .path("products[*].productCode").entityList(Long.class).hasSize(8);

        assertThat(statementCount() - before).isEqualTo(1);
    }

    @Test
    void loadsAllReviewsInOneAdditionalQueryEvenWithAliases() {
        long before = statementCount();

        graphQlTester.document("""
                        {
                            products {
                                productCode
                                reviews { reviewCode }
                                ratings: reviews { score }
                            }
                        }
                        """)
                .execute()
                .path("products[*].reviews[*].reviewCode").entityList(Long.class).hasSize(8)
                .path("products[*].ratings[*].score").entityList(Integer.class).hasSize(8);

        assertThat(statementCount() - before).isEqualTo(2);
    }
}
