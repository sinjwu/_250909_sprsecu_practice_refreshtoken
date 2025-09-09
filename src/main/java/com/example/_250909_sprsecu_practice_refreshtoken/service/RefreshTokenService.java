package com.example._250909_sprsecu_practice_refreshtoken.service;

import com.example._250909_sprsecu_practice_refreshtoken.dto.RefreshRequest;
import com.example._250909_sprsecu_practice_refreshtoken.entity.RefreshToken;
import com.example._250909_sprsecu_practice_refreshtoken.entity.User;
import com.example._250909_sprsecu_practice_refreshtoken.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    @Transactional
    public RefreshToken createRefreshToken(User user) {
//        refreshTokenRepository.deleteByUserId(user.getId());
        String newRefreshToken = tokenService.generateRefreshToken();
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(tokenService.getRefreshTokenExpiration());
        RefreshRequest dto = RefreshRequest.builder()
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .expiresAt(expiresAt)
                .build();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(dto.getRefreshToken());
        refreshToken.setUserId(dto.getUserId());
        refreshToken.setExpiresAt(dto.getExpiresAt());
        refreshToken.setUsed(false);
        return refreshTokenRepository.save(refreshToken);
    }
    public RefreshToken validateRefreshToken(String token) {
        Optional<RefreshToken> optionalToken = refreshTokenRepository.findByTokenAndUsedFalse(token);
        if (optionalToken.isEmpty()) {
            throw new RuntimeException("Invalid refresh token");
        }
        RefreshToken refreshToken = optionalToken.get();
        if(refreshToken.isExpired()) {
            throw new RuntimeException("Refresh token expired");
        }
        return refreshToken;
    }
    @Transactional
    public RefreshToken rotateRefreshToken(RefreshToken oldToken, User user) {
        oldToken.setUsed(true);
        refreshTokenRepository.save(oldToken);
        return createRefreshToken(user);
    }
    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}
