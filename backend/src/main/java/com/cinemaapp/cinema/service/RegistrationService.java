package com.cinemaapp.cinema.service;

import com.cinemaapp.cinema.dto.RegisterRequest;
import com.cinemaapp.cinema.entity.PendingRegistration;
import com.cinemaapp.cinema.repository.FanRepository;
import com.cinemaapp.cinema.repository.PendingRegistrationRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.cinemaapp.cinema.entity.Fan;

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

    // Verify OTP and complete registration
    public void verifyRegistrationOtp(String email, String enteredOtp) {

        email = email.trim().toLowerCase();

        // Find the pending registration
        PendingRegistration pendingRegistration =
                pendingRegistrationRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException("No pending registration found!")
                        );

        // Check whether OTP has expired
        if (LocalDateTime.now().isAfter(pendingRegistration.getExpiresAt())) {

            pendingRegistrationRepository.delete(pendingRegistration);

            throw new RuntimeException("OTP has expired. Please register again.");
        }

        // Check maximum incorrect attempts
        if (pendingRegistration.getFailedAttempts() >= 5) {
            throw new RuntimeException(
                    "Too many incorrect attempts. Please register again."
            );
        }

        // Verify entered OTP
        if (!otpService.verifyOtp(
                enteredOtp,
                pendingRegistration.getOtpHash()
        )) {

            pendingRegistration.setFailedAttempts(
                    pendingRegistration.getFailedAttempts() + 1
            );

            pendingRegistrationRepository.save(pendingRegistration);

            throw new RuntimeException("Invalid OTP!");
        }

        // Check whether the email has already been registered
        if (fanRepository.existsByEmail(email)) {
            pendingRegistrationRepository.delete(pendingRegistration);

            throw new RuntimeException("Email is already registered!");
        }

        // Create the actual Fan account
        Fan fan = new Fan(
                pendingRegistration.getEmail(),
                pendingRegistration.getPassword(),
                pendingRegistration.getFullName(),
                pendingRegistration.getPhone()
        );

        // Save the verified fan
        fanRepository.save(fan);

        // Delete temporary registration
        pendingRegistrationRepository.delete(pendingRegistration);
    }
}