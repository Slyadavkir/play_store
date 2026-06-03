package com.playstore.owner.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "review-service", path = "/api/reviews")
public interface ReviewServiceClient {

    @GetMapping("/app/{appId}")
    List<Map<String, Object>> getReviewsByApp(@PathVariable("appId") Long appId);

    @DeleteMapping("/{id}")
    String deleteReview(@PathVariable("id") Long reviewId);
}
