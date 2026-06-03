package com.playstore.review.service;

import com.playstore.review.dto.ReviewDto;
import java.util.List;

public interface ReviewService {
    ReviewDto addReview(ReviewDto reviewDto);
    List<ReviewDto> getReviewsByApp(Long appId);
    void deleteReview(Long reviewId);
    Double calculateAverageRating(Long appId);
}
