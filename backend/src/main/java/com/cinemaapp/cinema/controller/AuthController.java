package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.dto.AuthResponse;
import com.cinemaapp.cinema.dto.LoginRequest;
import com.cinemaapp.cinema.dto.RegisterRequest;
import com.cinemaapp.cinema.dto.VerifyOtpRequest;
import com.cinemaapp.cinema.entity.Fan;
import com.cinemaapp.cinema.service.AuthService;
import com.cinemaapp.cinema.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RegistrationService registrationService;

    public AuthController(
            AuthService authService,
            RegistrationService registrationService
    ) {
        this.authService = authService;
        this.registrationService = registrationService;
    }

    // Start registration and send OTP
    @PostMapping("/register")
    public ResponseEntity<String> registerFan(
            @RequestBody RegisterRequest request
    ) {

        registrationService.sendRegistrationOtp(request);

        return ResponseEntity.ok(
                "OTP sent successfully! Please check your email."
        );
    }

    // Verify OTP and complete registration
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody VerifyOtpRequest request
    ) {

        registrationService.verifyRegistrationOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(
                "Email verified successfully! Registration completed."
        );
    }

    // Fan Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginFan(@RequestBody LoginRequest request) {

        AuthResponse response = authService.loginFan(request);

        return ResponseEntity.ok(response);
    }
}