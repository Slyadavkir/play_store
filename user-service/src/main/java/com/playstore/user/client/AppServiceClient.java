package com.playstore.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "app-service", path = "/api/apps")
public interface AppServiceClient {

    @GetMapping("/{id}")
    Map<String, Object> getAppById(@PathVariable("id") Long appId);

    @GetMapping
    Map<String, Object> getAllApps(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction);

    @GetMapping("/search")
    Map<String, Object> searchApps(
            @RequestParam("name") String name,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);

    @GetMapping("/category/{category}")
    Map<String, Object> filterByCategory(
            @PathVariable("category") String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);

    @GetMapping("/rating/{rating}")
    Map<String, Object> filterByRating(
            @PathVariable("rating") Double rating,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);

    @PostMapping("/{id}/download")
    Map<String, Object> downloadApp(@PathVariable("id") Long appId);

    @GetMapping("/trending")
    Object getTrending();

    @GetMapping("/recent")
    Object getRecent();
}
