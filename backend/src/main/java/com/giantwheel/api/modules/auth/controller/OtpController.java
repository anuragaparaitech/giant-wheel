package com.giantwheel.api.modules.auth.controller;

import com.giantwheel.api.common.exception.BadRequestException;
import com.giantwheel.api.modules.auth.dto.EmailRequest;
import com.giantwheel.api.modules.auth.dto.MessageResponse;
import com.giantwheel.api.modules.auth.dto.ResetPasswordRequest;
import com.giantwheel.api.modules.auth.dto.ResetTokenResponse;
import com.giantwheel.api.modules.auth.dto.VerifyOtpRequest;
import com.giantwheel.api.modules.auth.service.OtpService;
import com.giantwheel.api.modules.auth.service.PasswordResetService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class OtpController {

    private final OtpService otpService;

    private final PasswordResetService passwordResetService;

    public OtpController(
            OtpService otpService,
            PasswordResetService passwordResetService) {

        this.otpService = otpService;
        this.passwordResetService = passwordResetService;
    }

    // 1. Send email verification OTP
    @PostMapping("/send-otp")
    public ResponseEntity<MessageResponse> sendOtp(
            @Valid @RequestBody EmailRequest request) {

        otpService.sendVerificationOtp(request.email());

        return ResponseEntity.ok(
                new MessageResponse(
                        "If the account is eligible, an OTP will be sent."));
    }

    // 2. Verify email OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<MessageResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        boolean verified = otpService.verifyEmailOtp(
                request.email(),
                request.otp());

        if (!verified) {

            throw new BadRequestException(
                    "Invalid or expired OTP");
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        "Email verified successfully"));
    }

    // 3. Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody EmailRequest request) {

        passwordResetService.forgotPassword(
                request.email());

        return ResponseEntity.ok(
                new MessageResponse(
                        "If the account exists, a password reset OTP will be sent."));
    }

    // 4. Verify password reset OTP
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<ResetTokenResponse> verifyResetOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        ResetTokenResponse response = passwordResetService.verifyResetOtp(
                request.email(),
                request.otp()).orElseThrow(
                        () -> new BadRequestException(
                                "Invalid or expired OTP"));

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(response);
    }

    // 5. Reset password
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.resetToken(),
                request.newPassword());

        return ResponseEntity.ok(
                new MessageResponse(
                        "Password reset successfully"));
    }
}