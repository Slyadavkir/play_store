package com.playstore.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "review-service", path = "/api/reviews")
public interface ReviewServiceClient {

    @PostMapping
    Map<String, Object> addReview(@RequestBody Map<String, Object> reviewData);

    @GetMapping("/app/{appId}")
    List<Map<String, Object>> getReviewsByApp(@PathVariable("appId") Long appId);
}
