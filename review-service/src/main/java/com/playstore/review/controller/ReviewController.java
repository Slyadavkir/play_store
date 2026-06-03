package com.playstore.review.controller;

import com.playstore.review.dto.ReviewDto;
import com.playstore.review.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewDto> addReview(@RequestBody ReviewDto reviewDto) {
        return new ResponseEntity<>(reviewService.addReview(reviewDto), HttpStatus.CREATED);
    }

    @GetMapping("/app/{appId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByApp(@PathVariable("appId") Long appId) {
        return ResponseEntity.ok(reviewService.getReviewsByApp(appId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable("id") Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok("Review deleted successfully.");
    }

    @GetMapping("/app/{appId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable("appId") Long appId) {
        return ResponseEntity.ok(reviewService.calculateAverageRating(appId));
    }
}
