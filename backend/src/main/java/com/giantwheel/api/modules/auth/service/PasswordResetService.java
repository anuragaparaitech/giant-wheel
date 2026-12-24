package com.giantwheel.api.modules.auth.service;

import com.giantwheel.api.common.exception.BadRequestException;
import com.giantwheel.api.modules.auth.dto.ResetTokenResponse;
import com.giantwheel.api.modules.auth.entity.OtpPurpose;
import com.giantwheel.api.modules.auth.entity.PasswordResetToken;
import com.giantwheel.api.modules.auth.repository.PasswordResetTokenRepository;
import com.giantwheel.api.modules.auth.repository.OtpVerificationRepository;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.entity.UserStatus;
import com.giantwheel.api.modules.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;

    private final PasswordResetTokenRepository tokenRepository;

    private final OtpVerificationRepository otpRepository;

    private final OtpService otpService;

    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final long TOKEN_EXPIRY_SECONDS = 600;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            OtpVerificationRepository otpRepository,
            OtpService otpService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.otpRepository = otpRepository;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
    }

    // Request password reset OTP
    public void forgotPassword(String email) {

        otpService.sendPasswordResetOtp(email);
    }

    // Verify OTP and generate reset token
    @Transactional
    public Optional<ResetTokenResponse> verifyResetOtp(
            String email,
            String otp) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        Optional<User> optionalUser =
                userRepository.findByEmailForUpdate(normalizedEmail);

        if (optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        if (user.getStatus() != UserStatus.ACTIVE) {
            return Optional.empty();
        }

        boolean valid = otpService.verifyAndConsumeOtp(
                user,
                otp,
                OtpPurpose.PASSWORD_RESET
        );

        if (!valid) {
            return Optional.empty();
        }

        Instant now = Instant.now();

        // Invalidate previous reset tokens
        tokenRepository.invalidateAllByUserId(
                user.getId(),
                now
        );

        String rawToken = generateResetToken();

        PasswordResetToken resetToken =
                new PasswordResetToken();

        resetToken.setUser(user);

        resetToken.setTokenHash(hashToken(rawToken));

        resetToken.setExpiresAt(
                now.plusSeconds(TOKEN_EXPIRY_SECONDS)
        );

        tokenRepository.saveAndFlush(resetToken);

        return Optional.of(
                new ResetTokenResponse(
                        "OTP verified successfully",
                        rawToken,
                        TOKEN_EXPIRY_SECONDS
                )
        );
    }

    // Update password
    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword) {

        if (newPassword == null ||
                newPassword.isBlank() ||
                newPassword.length() < 8 ||
                newPassword.length() > 64) {

            throw new BadRequestException(
                    "Password must contain 8 to 64 characters"
            );
        }

        if (newPassword.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password exceeds 72 bytes"
            );
        }

        String tokenHash = hashToken(rawToken);

        String email = tokenRepository
                .findEmailByActiveTokenHash(tokenHash)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Invalid or expired reset token"
                        )
                );

        User user = userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Invalid or expired reset token"
                        )
                );

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHashAndConsumedAtIsNull(tokenHash)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Invalid or expired reset token"
                        )
                );

        Instant now = Instant.now();

        if (!now.isBefore(resetToken.getExpiresAt()) ||
                user.getStatus() != UserStatus.ACTIVE ||
                !resetToken.getUser().getId().equals(user.getId())) {

            throw new BadRequestException(
                    "Invalid or expired reset token"
            );
        }

        // Prevent reuse of the current password
        if (passwordEncoder.matches(
                newPassword,
                user.getPasswordHash())) {

            throw new BadRequestException(
                    "New password must be different from current password"
            );
        }

        // Hash and save new password
        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        // Invalidate all existing reset tokens
        tokenRepository.invalidateAllByUserId(
                user.getId(),
                now
        );

        // Invalidate any outstanding password reset OTP
        otpRepository
                .findByUser_IdAndPurposeAndConsumedAtIsNull(
                        user.getId(),
                        OtpPurpose.PASSWORD_RESET
                )
                .ifPresent(verification -> {

                    verification.setConsumedAt(now);

                    otpRepository.save(verification);
                });
    }

    // Generate secure random reset token
    private String generateResetToken() {

        byte[] bytes = new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Store a SHA-256 hash of the random reset token
    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable",
                    exception
            );
        }
    }
}