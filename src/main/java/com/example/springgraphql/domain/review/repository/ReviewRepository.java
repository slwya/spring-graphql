package com.example.springgraphql.domain.review.repository;

import com.example.springgraphql.domain.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * <pre>
 * review jpa
 * </pre>
 */

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByProductCodeOrderByReviewCodeAsc(Long productCode);

    List<Review> findAllByProductCodeInOrderByReviewCodeAsc(Collection<Long> productCodes);

    @Transactional
    long deleteByReviewCode(Long reviewCode);
}
