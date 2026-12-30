package com.example.springgraphql.domain.review.service;

import com.example.springgraphql.domain.review.dto.ReviewInput;
import com.example.springgraphql.domain.review.entity.Review;
import com.example.springgraphql.domain.review.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReviewServiceTest {

    @Autowired
    ReviewService reviewService;

    @Autowired
    ReviewRepository reviewRepository;

    @Test
    void reviewByProductCodeReturnsOnlyMatchingReviews() {
        assertThat(reviewService.reviewByProductCode(3L)).singleElement().satisfies(review -> {
            assertThat(review.getProductCode()).isEqualTo(3L);
            assertThat(review.getContent()).isEqualTo("상품평3");
            assertThat(review.getScore()).isEqualTo(3);
        });
        assertThat(reviewService.reviewByProductCode(999L)).isEmpty();
    }

    @Test
    void deleteReviewRemovesOnlyTheSpecifiedReviewOfTheProduct() {
        assertThat(reviewService.insertReview(new ReviewInput(1L, null, "추가 상품평", 5))).isTrue();
        var reviews = reviewService.reviewByProductCode(1L);
        assertThat(reviews).extracting(Review::getContent).containsExactly("상품평1", "추가 상품평");

        Long newReviewCode = reviews.get(1).getReviewCode();
        assertThat(reviewService.deleteReview(newReviewCode)).isTrue();
        assertThat(reviewService.reviewByProductCode(1L))
                .extracting(Review::getReviewCode).containsExactly(1L);
    }

    @Test
    void databaseRejectsReviewWithoutProductEvenWhenBypassingService() {
        Review orphan = new Review(new ReviewInput(999L, null, "없는 상품", 3));
        assertThatThrownBy(() -> reviewRepository.saveAndFlush(orphan))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
