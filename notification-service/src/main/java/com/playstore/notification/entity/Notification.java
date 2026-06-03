package com.playstore.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long recipientId; // Can be user ID or owner ID, or 0 for broadcasted all-users

    @Column(nullable = false)
    private String recipientRole; // "USER", "OWNER", "ALL"

    @Column(length = 2000, nullable = false)
    private String message;

    private LocalDateTime sentAt;
}
