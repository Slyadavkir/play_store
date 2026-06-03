package com.playstore.notification.controller;

import com.playstore.notification.dto.NotificationDto;
import com.playstore.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @Autowired
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationDto> createNotification(@RequestBody NotificationDto dto) {
        return new ResponseEntity<>(notificationService.createNotification(dto), HttpStatus.CREATED);
    }

    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcast(@RequestParam("message") String message) {
        notificationService.broadcastNotification(message);
        return ResponseEntity.ok("Broadcast announcement created successfully.");
    }

    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<List<NotificationDto>> getNotifications(
            @PathVariable("recipientId") Long recipientId,
            @RequestParam("role") String role) {
        return ResponseEntity.ok(notificationService.getNotificationsForRecipient(recipientId, role));
    }
}
