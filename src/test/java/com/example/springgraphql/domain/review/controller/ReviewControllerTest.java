package com.example.springgraphql.domain.review.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.ResponseError;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureGraphQlTester
@Transactional
class ReviewControllerTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Test
    void insertReviewAddsToProductReviews() {
        graphQlTester.document("""
                        mutation {
                            insertReview(input: {productCode: 1, content: "두 번째 상품평", score: 5})
                        }
                        """)
                .execute()
                .path("insertReview").entity(Boolean.class).isEqualTo(true);

        graphQlTester.document("{ reviewByProductCode(productCode: 1) { productCode content score } }")
                .execute()
                .path("reviewByProductCode").matchesJsonStrictly("""
                        [
                            {"productCode": 1, "content": "상품평1", "score": 1},
                            {"productCode": 1, "content": "두 번째 상품평", "score": 5}
                        ]
                        """);
    }

    @Test
    void deleteReviewReturnsWhetherItRemovedAReview() {
        String mutation = "mutation { deleteReview(reviewCode: 2) }";
        graphQlTester.document(mutation).execute()
                .path("deleteReview").entity(Boolean.class).isEqualTo(true);
        graphQlTester.document("{ reviewByProductCode(productCode: 2) { reviewCode } }")
                .execute()
                .path("reviewByProductCode").matchesJsonStrictly("[]");
        graphQlTester.document(mutation).execute()
                .path("deleteReview").entity(Boolean.class).isEqualTo(false);
    }

    @Test
    void invalidProductCodeDoesNotDiscardOtherQueryResults() {
        graphQlTester.document("""
                        {
                            reviews: reviewByProductCode(productCode: 0) { content }
                            productByCode(productCode: 1) { productName }
                        }
                        """)
                .execute()
                .errors().satisfy(errors -> assertBadRequest(errors, "reviews"))
                .path("reviews").valueIsNull()
                .path("productByCode.productName").entity(String.class).isEqualTo("상품명1");
    }

    @Test
    void insertReviewRejectsUnknownProduct() {
        graphQlTester.document("""
                        mutation {
                            insertReview(input: {productCode: 999, content: "없는 상품", score: 4})
                        }
                        """)
                .execute()
                .errors().satisfy(errors -> {
                    ResponseError error = assertBadRequest(errors, "insertReview");
                    assertThat(error.getMessage()).isEqualTo("존재하지 않는 상품입니다.");
                })
                .path("insertReview").valueIsNull();
    }

    @Test
    void insertReviewRejectsNegativeScore() {
        graphQlTester.document("""
                        mutation {
                            insertReview(input: {productCode: 1, content: "잘못된 점수", score: -1})
                        }
                        """)
                .execute()
                .errors().satisfy(errors -> assertBadRequest(errors, "insertReview"))
                .path("insertReview").valueIsNull();
    }

    private static ResponseError assertBadRequest(List<ResponseError> errors, String path) {
        assertThat(errors).hasSize(1);
        ResponseError error = errors.get(0);
        assertThat(error.getPath()).isEqualTo(path);
        assertThat(error.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        assertThat(error.getExtensions())
                .containsEntry("status", 400)
                .containsEntry("exceptionMessage", "BAD_REQUEST");
        return error;
    }
}
