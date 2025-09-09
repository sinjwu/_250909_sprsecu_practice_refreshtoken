package com.example._250909_sprsecu_practice_refreshtoken.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshRequest {
    private String refreshToken;
    private Long userId;
    private LocalDateTime expiresAt;
}
