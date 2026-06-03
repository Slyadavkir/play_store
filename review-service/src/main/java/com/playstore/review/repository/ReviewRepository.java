package com.playstore.review.repository;

import com.playstore.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByAppIdOrderByCreatedAtDesc(Long appId);
    List<Review> findByAppId(Long appId);
}
