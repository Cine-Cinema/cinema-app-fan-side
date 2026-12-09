package com.cinemaapp.cinema.controller;

import com.cinemaapp.cinema.dto.AuthResponse;
import com.cinemaapp.cinema.dto.LoginRequest;
import com.cinemaapp.cinema.dto.RegisterRequest;
import com.cinemaapp.cinema.dto.VerifyOtpRequest;
import com.cinemaapp.cinema.service.AuthService;
import com.cinemaapp.cinema.service.RegistrationService;
import com.cinemaapp.cinema.dto.ResendOtpRequest;
import com.cinemaapp.cinema.dto.RefreshTokenRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cinemaapp.cinema.dto.ForgotPasswordRequest;
import com.cinemaapp.cinema.service.PasswordResetService;
import com.cinemaapp.cinema.dto.ResetPasswordRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RegistrationService registrationService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            AuthService authService,
            RegistrationService registrationService,
            PasswordResetService passwordResetService
    ) {
        this.authService = authService;
        this.registrationService = registrationService;
        this.passwordResetService = passwordResetService;
    }

    // Send registration OTP
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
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
                "Email verified! Registration completed successfully."
        );
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<String> resendOtp(
            @RequestBody ResendOtpRequest request) {

        registrationService.resendRegistrationOtp(request.getEmail());

        return ResponseEntity.ok(
                "A new OTP has been sent to your email."
        );
    }

    // Fan Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginFan(
            @RequestBody LoginRequest request
    ) {

        AuthResponse response = authService.loginFan(request);

        return ResponseEntity.ok(response);
    }

    // Refresh access token
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @RequestBody RefreshTokenRequest request
    ) {
        AuthResponse response = authService.refreshAccessToken(
                request.getRefreshToken()
        );
        return ResponseEntity.ok(response);
    }

    // Fan Logout
    @PostMapping("/logout")
    public ResponseEntity<String> logoutFan(
            @RequestBody RefreshTokenRequest request
    ) {
        authService.logoutFan(request.getRefreshToken());
        return ResponseEntity.ok("Logged out successfully.");
    }

    // Send password reset link
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestBody ForgotPasswordRequest request
    ) {

        passwordResetService.sendResetLink(request.getEmail());

        return ResponseEntity.ok(
                "If an account exists with that email, a password reset link has been sent."
        );
    }

    // Reset fan password
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestBody ResetPasswordRequest request
    ) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                "Password updated successfully. You can now log in."
        );
    }
}