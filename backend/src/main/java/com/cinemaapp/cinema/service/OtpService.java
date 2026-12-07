package com.cinemaapp.cinema.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class OtpService {

    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public OtpService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    // Generate a random six-digit OTP
    public String generateOtp() {

        int number = secureRandom.nextInt(1_000_000);

        return String.format("%06d", number);   // Generate a random number with 6 digits (ex; if Generated number = 52, then OTP = 000052
    }

    // Hash the OTP before storing it
    public String hashOtp(String otp) {

        return passwordEncoder.encode(otp);
    }

    // Check whether the entered OTP matches the stored hash
    public boolean verifyOtp(String enteredOtp, String storedOtpHash) {

        return passwordEncoder.matches(enteredOtp, storedOtpHash);
    }
}