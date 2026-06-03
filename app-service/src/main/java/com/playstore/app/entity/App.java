package com.playstore.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "apps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class App {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String version;

    private LocalDate releaseDate;

    private Double rating;

    @Column(nullable = false)
    private String category;

    private Boolean visibility; // true = visible, false = restricted/hidden

    private Integer downloadCount;

    @Column(nullable = false)
    private Long ownerId;
}
