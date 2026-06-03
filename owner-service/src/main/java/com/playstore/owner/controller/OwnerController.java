package com.playstore.owner.controller;

import com.playstore.owner.client.AppServiceClient;
import com.playstore.owner.client.NotificationServiceClient;
import com.playstore.owner.client.ReviewServiceClient;
import com.playstore.owner.dto.OwnerDto;
import com.playstore.owner.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {

    private final OwnerService ownerService;
    private final AppServiceClient appServiceClient;
    private final ReviewServiceClient reviewServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    @Autowired
    public OwnerController(OwnerService ownerService, AppServiceClient appServiceClient,
                           ReviewServiceClient reviewServiceClient, NotificationServiceClient notificationServiceClient) {
        this.ownerService = ownerService;
        this.appServiceClient = appServiceClient;
        this.reviewServiceClient = reviewServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @PostMapping("/register")
    public ResponseEntity<OwnerDto> register(@RequestBody OwnerDto ownerDto) {
        return new ResponseEntity<>(ownerService.registerOwner(ownerDto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credentials) {
        String token = ownerService.loginOwner(credentials.get("username"), credentials.get("password"));
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("role", "OWNER");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<OwnerDto> getProfile(@RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(ownerService.getOwnerById(ownerId));
    }

    // App CRUD Proxies via Feign Client
    @PostMapping("/apps")
    public ResponseEntity<Map<String, Object>> createApp(@RequestBody Map<String, Object> appData,
                                                         @RequestHeader("X-User-Id") Long ownerId) {
        return new ResponseEntity<>(appServiceClient.createApp(appData, ownerId), HttpStatus.CREATED);
    }

    @PutMapping("/apps/{id}")
    public ResponseEntity<Map<String, Object>> updateApp(@PathVariable("id") Long appId,
                                                         @RequestBody Map<String, Object> appData,
                                                         @RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(appServiceClient.updateApp(appId, appData, ownerId));
    }

    @DeleteMapping("/apps/{id}")
    public ResponseEntity<String> deleteApp(@PathVariable("id") Long appId,
                                            @RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(appServiceClient.deleteApp(appId, ownerId));
    }

    @GetMapping("/apps")
    public ResponseEntity<List<Map<String, Object>>> getMyApps(@RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(appServiceClient.getAppsByOwner(ownerId));
    }

    @GetMapping("/apps/{id}")
    public ResponseEntity<Map<String, Object>> getAppDetails(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(appServiceClient.getAppById(appId));
    }

    @PutMapping("/apps/{id}/visibility")
    public ResponseEntity<Map<String, Object>> changeVisibility(@PathVariable("id") Long appId,
                                                                @RequestParam("visible") Boolean visible,
                                                                @RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(appServiceClient.changeVisibility(appId, visible, ownerId));
    }

    // Review proxy
    @GetMapping("/apps/{id}/reviews")
    public ResponseEntity<List<Map<String, Object>>> getAppReviews(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(reviewServiceClient.getReviewsByApp(appId));
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Map<String, String>> deleteReview(@PathVariable("reviewId") Long reviewId) {
        reviewServiceClient.deleteReview(reviewId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Review deleted successfully.");
        return ResponseEntity.ok(response);
    }

    // Announcement sender to NotificationService
    @PostMapping("/apps/{id}/announce")
    public ResponseEntity<Map<String, Object>> announceUpdate(@PathVariable("id") Long appId,
                                                              @RequestBody Map<String, String> announcementData,
                                                              @RequestHeader("X-User-Id") Long ownerId) {
        Map<String, Object> app = appServiceClient.getAppById(appId);
        String version = announcementData.getOrDefault("version", String.valueOf(app.get("version")));
        String text = announcementData.getOrDefault("message", "We released a new version of the app!");

        if (!version.equals(String.valueOf(app.get("version")))) {
            app.put("version", version);
            appServiceClient.updateApp(appId, app, ownerId);
        }

        String finalMessage = String.format("Update announced for app '%s' (New Version: %s): %s", app.get("name"), version, text);
        
        // Broadcast to all users (we simulate this by calling a broadcast endpoint on NotificationService)
        notificationServiceClient.broadcastAnnouncement(finalMessage);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Announcement sent successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getNotifications(@RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(notificationServiceClient.getNotifications(ownerId, "OWNER"));
    }
}
