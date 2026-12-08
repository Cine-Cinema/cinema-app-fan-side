package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.entity.Fan;
import com.cinemaapp.cinema.entity.PasswordResetToken;
import com.cinemaapp.cinema.repository.FanRepository;
import com.cinemaapp.cinema.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

    private final FanRepository fanRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public PasswordResetService(
            FanRepository fanRepository,
            PasswordResetTokenRepository tokenRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder
    ) {
        this.fanRepository = fanRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void sendResetLink(String email) {

        // Find the fan using their email
        var fanOptional = fanRepository.findByEmail(email);

        if (fanOptional.isEmpty()) {
            return;
        }

        Fan fan = fanOptional.get();

        // Remove previous reset tokens for this fan
        tokenRepository.deleteAllByFan(fan);

        // Generate a secure random token
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Hash the token before saving it
        String tokenHash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            tokenHash = HexFormat.of().formatHex(hashBytes);

        } catch (Exception e) {
            throw new RuntimeException("Could not generate reset token", e);
        }

        // Set token expiry to 15 minutes
        PasswordResetToken resetToken = new PasswordResetToken(
                fan,
                tokenHash,
                LocalDateTime.now().plusMinutes(15)
        );

        tokenRepository.save(resetToken);

        // Create the password reset link
        String resetLink = frontendUrl
                + "/reset-password?token="
                + rawToken;

        // Send the email
        emailService.sendPasswordResetEmail(
                fan.getEmail(),
                resetLink
        );
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        if (rawToken == null || rawToken.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("Invalid password reset request.");
        }

        // Hash the token received from the frontend
        String tokenHash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            tokenHash = HexFormat.of().formatHex(hashBytes);

        } catch (Exception e) {
            throw new RuntimeException("Could not verify reset token.", e);
        }

        // Find the reset token in the database
        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid or expired reset link.")
                );

        // Check whether the token has already been used or expired
        if (resetToken.isUsed()
                || !resetToken.getExpiryDate().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException("Invalid or expired reset link.");
        }

        // Update the fan's password using BCrypt
        Fan fan = resetToken.getFan();

        fan.setPassword(passwordEncoder.encode(newPassword));

        fanRepository.save(fan);

        // Mark the token as used
        resetToken.setUsed(true);

        tokenRepository.save(resetToken);

        // Invalidate any other reset links for this fan
        tokenRepository.deleteAllByFan(fan);
    }
}