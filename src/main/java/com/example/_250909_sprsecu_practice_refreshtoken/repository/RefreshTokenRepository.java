package com.example._250909_sprsecu_practice_refreshtoken.repository;

import com.example._250909_sprsecu_practice_refreshtoken.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenAndUsedFalse(String token);
    void deleteByUserId(Long userId);
    void deleteByToken(String token);
}
