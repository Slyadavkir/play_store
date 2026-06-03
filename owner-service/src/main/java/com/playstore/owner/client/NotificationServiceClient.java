package com.playstore.owner.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "notification-service", path = "/api/notifications")
public interface NotificationServiceClient {

    @PostMapping
    Map<String, Object> createNotification(@RequestBody Map<String, Object> notificationData);

    @PostMapping("/broadcast")
    void broadcastAnnouncement(@RequestParam("message") String message);

    @GetMapping("/recipient/{recipientId}")
    List<Map<String, Object>> getNotifications(@PathVariable("recipientId") Long recipientId, @RequestParam("role") String role);
}
