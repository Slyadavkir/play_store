package com.playstore.notification.service;

import com.playstore.notification.dto.NotificationDto;
import java.util.List;

public interface NotificationService {
    NotificationDto createNotification(NotificationDto notificationDto);
    List<NotificationDto> getNotificationsForRecipient(Long recipientId, String role);
    void broadcastNotification(String message);
}
