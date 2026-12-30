package com.example.springgraphql.domain.review.service;

import com.example.springgraphql.domain.product.exception.ProductNotFoundException;
import com.example.springgraphql.domain.product.repository.ProductRepository;
import com.example.springgraphql.domain.review.dto.ReviewInput;
import com.example.springgraphql.domain.review.entity.Review;
import com.example.springgraphql.domain.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 상품평 관련 service
 * </pre>
 */
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ReviewService(ReviewRepository reviewRepository, ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    /**
     * 상품평 조회
     * @param productCode 상품 코드
     * @return 상품평 목록
     */
    public List<Review> reviewByProductCode(Long productCode) {
        return reviewRepository.findAllByProductCodeOrderByReviewCodeAsc(productCode);
    }

    public Map<Long, List<Review>> reviewsByProductCodes(Collection<Long> productCodes) {
        return reviewRepository.findAllByProductCodeInOrderByReviewCodeAsc(productCodes).stream()
                .collect(Collectors.groupingBy(Review::getProductCode));
    }

    /**
     * 상품평 입력
     * @param reviewInput 상품평input
     * @return 입력 결과
     */
    @Transactional
    public boolean insertReview(ReviewInput reviewInput) {
        if (!productRepository.existsById(reviewInput.productCode())) {
            throw new ProductNotFoundException();
        }
        reviewRepository.save(new Review(reviewInput));
        return true;
    }

    /**
     * 상품평 삭제
     * @param reviewCode 상품평 코드
     * @return 삭제 결과
     */
    public boolean deleteReview(Long reviewCode) {
        return reviewRepository.deleteByReviewCode(reviewCode) > 0;
    }
}
