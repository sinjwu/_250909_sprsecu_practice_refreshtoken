package com.example._250909_sprsecu_practice_refreshtoken.controller;

import com.example._250909_sprsecu_practice_refreshtoken.dto.LoginRequest;
import com.example._250909_sprsecu_practice_refreshtoken.dto.RefreshRequest;
import com.example._250909_sprsecu_practice_refreshtoken.dto.TokenResponse;
import com.example._250909_sprsecu_practice_refreshtoken.entity.RefreshToken;
import com.example._250909_sprsecu_practice_refreshtoken.entity.User;
import com.example._250909_sprsecu_practice_refreshtoken.repository.UserRepository;
import com.example._250909_sprsecu_practice_refreshtoken.service.RefreshTokenService;
import com.example._250909_sprsecu_practice_refreshtoken.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());
        if(optionalUser.isEmpty() || !passwordEncoder.matches(request.getPassword(), optionalUser.get().getPassword())) {
            return ResponseEntity.badRequest().build();
        }
        User user = optionalUser.get();
        String accessToken = tokenService.generateAccessToken(user);
        RefreshToken refreshTokenEntity = refreshTokenService.createRefreshToken(user);
        TokenResponse response = new TokenResponse(
                accessToken,
                refreshTokenEntity.getToken(),
                tokenService.getAccessTokenExpiration()
        );
        return ResponseEntity.ok(response);
    }
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            RefreshToken refreshToken = refreshTokenService.validateRefreshToken(request.getRefreshToken());
            Optional<User> optionalUser = userRepository.findById(refreshToken.getUserId());

            if(optionalUser.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            User user = optionalUser.get();
            String newAccessToken = tokenService.generateAccessToken(user);
            RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(refreshToken, user);
            TokenResponse response = new TokenResponse(
                    newAccessToken,
                    newRefreshToken.getToken(),
                    tokenService.getAccessTokenExpiration()
            );
            return ResponseEntity.ok(response);
        } catch(RuntimeException e) {
            return ResponseEntity.status(401).build();
        }
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest request) {
        try {
            RefreshToken refreshToken = refreshTokenService
                    .validateRefreshToken(request.getRefreshToken());
            refreshTokenService.revokeAllUserTokens(refreshToken.getUserId());
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).build();
        }
    }
}