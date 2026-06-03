package com.playstore.notification.service;

import com.playstore.notification.dto.NotificationDto;
import com.playstore.notification.entity.Notification;
import com.playstore.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public NotificationDto createNotification(NotificationDto notificationDto) {
        Notification notification = Notification.builder()
                .recipientId(notificationDto.getRecipientId())
                .recipientRole(notificationDto.getRecipientRole())
                .message(notificationDto.getMessage())
                .sentAt(LocalDateTime.now())
                .build();
        
        // Print simulated email out to the console for demonstration
        System.out.println("----------------------------------------");
        System.out.println("SIMULATING EMAIL / ASYNC NOTIFICATION SEND:");
        System.out.println("To Recipient ID: " + notification.getRecipientId());
        System.out.println("Recipient Role:  " + notification.getRecipientRole());
        System.out.println("Message Content: " + notification.getMessage());
        System.out.println("Sent Timestamp:  " + notification.getSentAt());
        System.out.println("----------------------------------------");

        Notification saved = notificationRepository.save(notification);
        return mapToDto(saved);
    }

    @Override
    public List<NotificationDto> getNotificationsForRecipient(Long recipientId, String role) {
        // Fetch specific notification, and also fetch broadcasted ones ("ALL") if role is USER
        List<Notification> notifications = new ArrayList<>(notificationRepository.findByRecipientIdAndRecipientRoleOrderBySentAtDesc(recipientId, role));
        if (role.equalsIgnoreCase("USER")) {
            notifications.addAll(notificationRepository.findByRecipientRoleOrderBySentAtDesc("ALL"));
        }
        
        return notifications.stream()
                .map(this::mapToDto)
                .sorted((a, b) -> b.getSentAt().compareTo(a.getSentAt())) // sort descending
                .collect(Collectors.toList());
    }

    @Override
    public void broadcastNotification(String message) {
        Notification notification = Notification.builder()
                .recipientId(0L)
                .recipientRole("ALL")
                .message(message)
                .sentAt(LocalDateTime.now())
                .build();
        
        System.out.println("----------------------------------------");
        System.out.println("BROADCASTING ANNOUNCEMENT TO ALL USERS:");
        System.out.println("Message Content: " + notification.getMessage());
        System.out.println("----------------------------------------");

        notificationRepository.save(notification);
    }

    private NotificationDto mapToDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .recipientRole(n.getRecipientRole())
                .message(n.getMessage())
                .sentAt(n.getSentAt())
                .build();
    }
}
