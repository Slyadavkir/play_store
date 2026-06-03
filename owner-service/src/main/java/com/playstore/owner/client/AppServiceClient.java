package com.playstore.owner.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "app-service", path = "/api/apps")
public interface AppServiceClient {

    @PostMapping
    Map<String, Object> createApp(@RequestBody Map<String, Object> appData, @RequestHeader("X-User-Id") Long ownerId);

    @PutMapping("/{id}")
    Map<String, Object> updateApp(@PathVariable("id") Long appId, @RequestBody Map<String, Object> appData, @RequestHeader("X-User-Id") Long ownerId);

    @DeleteMapping("/{id}")
    String deleteApp(@PathVariable("id") Long appId, @RequestHeader("X-User-Id") Long ownerId);

    @GetMapping("/{id}")
    Map<String, Object> getAppById(@PathVariable("id") Long appId);

    @GetMapping("/owner")
    List<Map<String, Object>> getAppsByOwner(@RequestHeader("X-User-Id") Long ownerId);

    @PutMapping("/{id}/visibility")
    Map<String, Object> changeVisibility(@PathVariable("id") Long appId, @RequestParam("visible") Boolean visible, @RequestHeader("X-User-Id") Long ownerId);
}
