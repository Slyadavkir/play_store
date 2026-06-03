package com.playstore.review.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDto {
    private Long id;
    private Long appId;
    private String username;
    private String comment;
    private Double rating;
    private LocalDateTime createdAt;
}
