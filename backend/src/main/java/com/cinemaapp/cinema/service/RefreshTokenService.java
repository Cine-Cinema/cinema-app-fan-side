package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Fan;
import com.cinemaapp.cinema.entity.RefreshToken;
import com.cinemaapp.cinema.repository.RefreshTokenRepository;
import com.cinemaapp.cinema.repository.FanRepository;
import org.springframework.beans.factory.annotation.Value;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final FanRepository fanRepository;
    private final long refreshExpirationMs;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            FanRepository fanRepository,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.fanRepository = fanRepository;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    // Generate a secure random refresh token
    public String generateRefreshToken() {

        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Convert the raw refresh token into a SHA-256 hash
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable", exception);
        }
    }

    // Create and save a refresh token
    @Transactional
    public String createRefreshToken(Fan fan) {

        String rawToken = generateRefreshToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setToken(hashToken(rawToken));
        refreshToken.setFan(fan);
        refreshToken.setExpiryDate(
                LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000)
        );
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // Validate a refresh token and return its owner
    @Transactional(readOnly = true)
    public Fan validateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(tokenHash)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token has expired");
        }

        return refreshToken.getFan();
    }

    // Revoke a refresh token
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByToken(tokenHash)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    // Rotate an existing refresh token
    @Transactional
    public RotationResult rotateRefreshToken(String rawToken) {

        // Hash the received refresh token
        String tokenHash = hashToken(rawToken);

        // Find the refresh token in the database
        RefreshToken oldToken = refreshTokenRepository
                .findByToken(tokenHash)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        // Check whether the token was already revoked
        if (oldToken.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }

        // Check whether the token has expired
        if (oldToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token has expired");
        }

        // Get the fan who owns this token
        Fan fan = oldToken.getFan();

        // Revoke the old refresh token
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        // Generate a new refresh token
        String newRawToken = createRefreshToken(fan);

        // Return the fan and new refresh token
        return new RotationResult(fan, newRawToken);
    }

    // Result of refresh-token rotation
    public record RotationResult(Fan fan, String refreshToken) {
    }
}