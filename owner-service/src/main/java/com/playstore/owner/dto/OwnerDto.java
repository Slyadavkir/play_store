package com.playstore.owner.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerDto {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String role;
}
