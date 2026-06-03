package com.playstore.user.controller;

import com.playstore.user.client.AppServiceClient;
import com.playstore.user.client.NotificationServiceClient;
import com.playstore.user.client.ReviewServiceClient;
import com.playstore.user.dto.UserDto;
import com.playstore.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AppServiceClient appServiceClient;
    private final ReviewServiceClient reviewServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    @Autowired
    public UserController(UserService userService, AppServiceClient appServiceClient,
                          ReviewServiceClient reviewServiceClient, NotificationServiceClient notificationServiceClient) {
        this.userService = userService;
        this.appServiceClient = appServiceClient;
        this.reviewServiceClient = reviewServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody UserDto userDto) {
        return new ResponseEntity<>(userService.registerUser(userDto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credentials) {
        String token = userService.loginUser(credentials.get("username"), credentials.get("password"));
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("role", "USER");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    // App Proxy Endpoints calling AppService via Feign Client
    @GetMapping("/apps")
    public ResponseEntity<Map<String, Object>> getAllApps(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction) {
        return ResponseEntity.ok(appServiceClient.getAllApps(page, size, sortBy, direction));
    }

    @GetMapping("/apps/search")
    public ResponseEntity<Map<String, Object>> searchApps(
            @RequestParam("name") String name,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(appServiceClient.searchApps(name, page, size));
    }

    @GetMapping("/apps/category/{category}")
    public ResponseEntity<Map<String, Object>> filterByCategory(
            @PathVariable("category") String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(appServiceClient.filterByCategory(category, page, size));
    }

    @GetMapping("/apps/rating/{rating}")
    public ResponseEntity<Map<String, Object>> filterByRating(
            @PathVariable("rating") Double rating,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(appServiceClient.filterByRating(rating, page, size));
    }

    @GetMapping("/apps/trending")
    public ResponseEntity<Object> getTrendingApps() {
        return ResponseEntity.ok(appServiceClient.getTrending());
    }

    @GetMapping("/apps/recent")
    public ResponseEntity<Object> getRecentlyUpdatedApps() {
        return ResponseEntity.ok(appServiceClient.getRecent());
    }

    @GetMapping("/apps/{id}")
    public ResponseEntity<Map<String, Object>> getAppById(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(appServiceClient.getAppById(appId));
    }

    @PostMapping("/apps/{id}/download")
    public ResponseEntity<Map<String, Object>> downloadApp(@PathVariable("id") Long appId,
                                                           @RequestHeader("X-User-Id") Long userId) {
        // Trigger download count increment
        Map<String, Object> app = appServiceClient.downloadApp(appId);
        
        // Notify Owner of download
        try {
            UserDto user = userService.getUserById(userId);
            Map<String, Object> notification = new HashMap<>();
            notification.put("recipientId", app.get("ownerId"));
            notification.put("recipientRole", "OWNER");
            notification.put("message", String.format("User %s downloaded your app '%s'.", user.getUsername(), app.get("name")));
            notificationServiceClient.createNotification(notification);
        } catch (Exception e) {
            System.err.println("Could not create owner notification: " + e.getMessage());
        }
        
        return ResponseEntity.ok(app);
    }

    // Review proxy endpoints
    @PostMapping("/apps/{id}/review")
    public ResponseEntity<Map<String, Object>> addReview(@PathVariable("id") Long appId,
                                                         @RequestBody Map<String, Object> reviewData,
                                                         @RequestHeader("X-User-Id") Long userId) {
        UserDto user = userService.getUserById(userId);
        reviewData.put("appId", appId);
        reviewData.put("username", user.getUsername());
        return new ResponseEntity<>(reviewServiceClient.addReview(reviewData), HttpStatus.CREATED);
    }

    @GetMapping("/apps/{id}/reviews")
    public ResponseEntity<List<Map<String, Object>>> getAppReviews(@PathVariable("id") Long appId) {
        return ResponseEntity.ok(reviewServiceClient.getReviewsByApp(appId));
    }

    // Notification Fetching
    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getNotifications(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(notificationServiceClient.getNotifications(userId, "USER"));
    }
}
