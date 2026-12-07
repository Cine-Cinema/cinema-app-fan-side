package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.RegisterRequest;
import com.cinemaapp.cinema.entity.PendingRegistration;
import com.cinemaapp.cinema.repository.FanRepository;
import com.cinemaapp.cinema.repository.PendingRegistrationRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RegistrationService {

    private final FanRepository fanRepository;
    private final PendingRegistrationRepository pendingRegistrationRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final EmailService emailService;

    public RegistrationService(
            FanRepository fanRepository,
            PendingRegistrationRepository pendingRegistrationRepository,
            PasswordEncoder passwordEncoder,
            OtpService otpService,
            EmailService emailService
    ) {
        this.fanRepository = fanRepository;
        this.pendingRegistrationRepository = pendingRegistrationRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.emailService = emailService;
    }

    // Start registration and send OTP
    public void sendRegistrationOtp(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check whether the email is already registered
        if (fanRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already registered!");
        }

        // Generate OTP
        String otp = otpService.generateOtp();

        // Hash password and OTP
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        String hashedOtp = otpService.hashOtp(otp);

        // Set OTP expiry time (5 minutes)
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);

        // Create temporary registration
        PendingRegistration pendingRegistration =
                pendingRegistrationRepository.findByEmail(email)
                        .orElse(new PendingRegistration(
                                email,
                                hashedPassword,
                                request.getFullName(),
                                request.getPhone(),
                                hashedOtp,
                                expiryTime
                        ));

        // Update existing pending registration if one exists
        pendingRegistration.setPassword(hashedPassword);
        pendingRegistration.setFullName(request.getFullName());
        pendingRegistration.setPhone(request.getPhone());
        pendingRegistration.setOtpHash(hashedOtp);
        pendingRegistration.setExpiresAt(expiryTime);
        pendingRegistration.setFailedAttempts(0);

        pendingRegistrationRepository.save(pendingRegistration);

        // Send OTP email
        emailService.sendOtpEmail(email, otp);
    }
}