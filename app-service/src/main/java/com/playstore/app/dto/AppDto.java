package com.playstore.app.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDto {
    private Long id;
    private String name;
    private String description;
    private String version;
    private LocalDate releaseDate;
    private Double rating;
    private String category;
    private Boolean visibility;
    private Integer downloadCount;
    private Long ownerId;
}
