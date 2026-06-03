package com.playstore.review.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "app-service", path = "/api/apps")
public interface AppServiceClient {

    @PutMapping("/{id}/rating")
    void updateRating(@PathVariable("id") Long appId, @RequestParam("rating") Double rating);
}
