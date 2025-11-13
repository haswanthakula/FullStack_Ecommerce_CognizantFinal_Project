package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    List<ProductReview> findByProductId(String productId);


    boolean existsByProductIdAndReviewerEmail(String productId, String reviewerEmail);
}
