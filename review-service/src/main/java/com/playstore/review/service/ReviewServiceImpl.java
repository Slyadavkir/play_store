package com.playstore.review.service;

import com.playstore.review.client.AppServiceClient;
import com.playstore.review.dto.ReviewDto;
import com.playstore.review.entity.Review;
import com.playstore.review.exception.ResourceNotFoundException;
import com.playstore.review.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final AppServiceClient appServiceClient;

    @Autowired
    public ReviewServiceImpl(ReviewRepository reviewRepository, AppServiceClient appServiceClient) {
        this.reviewRepository = reviewRepository;
        this.appServiceClient = appServiceClient;
    }

    @Override
    public ReviewDto addReview(ReviewDto reviewDto) {
        Review review = Review.builder()
                .appId(reviewDto.getAppId())
                .username(reviewDto.getUsername())
                .comment(reviewDto.getComment())
                .rating(reviewDto.getRating())
                .createdAt(LocalDateTime.now())
                .build();
        
        Review savedReview = reviewRepository.save(review);
        
        // Recalculate rating and sync with AppService
        updateAppServiceRating(reviewDto.getAppId());
        
        return mapToDto(savedReview);
    }

    @Override
    public List<ReviewDto> getReviewsByApp(Long appId) {
        return reviewRepository.findByAppIdOrderByCreatedAtDesc(appId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        Long appId = review.getAppId();
        reviewRepository.delete(review);
        
        // Recalculate rating and sync with AppService
        updateAppServiceRating(appId);
    }

    @Override
    public Double calculateAverageRating(Long appId) {
        List<Review> reviews = reviewRepository.findByAppId(appId);
        if (reviews.isEmpty()) {
            return 0.0;
        }
        double sum = reviews.stream().mapToDouble(Review::getRating).sum();
        double avg = sum / reviews.size();
        return Math.round(avg * 10.0) / 10.0; // round to 1 decimal place
    }

    private void updateAppServiceRating(Long appId) {
        try {
            Double averageRating = calculateAverageRating(appId);
            appServiceClient.updateRating(appId, averageRating);
        } catch (Exception e) {
            // Log warning but don't break transaction if AppService is temporarily down
            System.err.println("Could not update app-service rating via Feign: " + e.getMessage());
        }
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .appId(review.getAppId())
                .username(review.getUsername())
                .comment(review.getComment())
                .rating(review.getRating())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
