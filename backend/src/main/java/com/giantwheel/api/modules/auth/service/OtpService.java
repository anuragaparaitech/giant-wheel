package com.giantwheel.api.modules.auth.service;

import com.giantwheel.api.modules.auth.entity.OtpPurpose;
import com.giantwheel.api.modules.auth.entity.OtpVerification;
import com.giantwheel.api.modules.auth.repository.OtpVerificationRepository;
import com.giantwheel.api.modules.notification.service.EmailService;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.entity.UserStatus;
import com.giantwheel.api.modules.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
public class OtpService {

    private final UserRepository userRepository;

    private final OtpVerificationRepository otpRepository;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final long OTP_EXPIRY_SECONDS = 300;

    private static final long RESEND_COOLDOWN_SECONDS = 60;

    private static final int MAX_ATTEMPTS = 5;

    public OtpService(
            UserRepository userRepository,
            OtpVerificationRepository otpRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Generate a six-digit OTP
    private String generateOtp() {

        return String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000));
    }

    // Send OTP for email verification
    @Transactional
    public void sendVerificationOtp(String email) {

        sendOtp(email, OtpPurpose.EMAIL_VERIFICATION);
    }

    // Send OTP for password recovery
    @Transactional
    public void sendPasswordResetOtp(String email) {

        sendOtp(email, OtpPurpose.PASSWORD_RESET);
    }

    // Common OTP generation logic
    private void sendOtp(String email, OtpPurpose purpose) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        Optional<User> optionalUser = userRepository.findByEmailForUpdate(normalizedEmail);

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        if (user.getStatus() != UserStatus.ACTIVE) {
            return;
        }

        if (purpose == OtpPurpose.EMAIL_VERIFICATION
                && user.isEmailVerified()) {
            return;
        }

        Instant now = Instant.now();

        Optional<OtpVerification> latestOtp = otpRepository
                .findFirstByUser_IdAndPurposeOrderByCreatedAtDesc(
                        user.getId(),
                        purpose);

        // Prevent immediate OTP resend
        if (latestOtp.isPresent()) {

            Instant nextAllowedTime = latestOtp.get()
                    .getCreatedAt()
                    .plusSeconds(RESEND_COOLDOWN_SECONDS);

            if (now.isBefore(nextAllowedTime)) {
                return;
            }
        }

        // Invalidate previous unused OTP
        otpRepository
                .findByUser_IdAndPurposeAndConsumedAtIsNull(
                        user.getId(),
                        purpose)
                .ifPresent(previousOtp -> {

                    previousOtp.setConsumedAt(now);

                    otpRepository.saveAndFlush(previousOtp);
                });

        String otp = generateOtp();

        OtpVerification verification = new OtpVerification();

        verification.setUser(user);
        verification.setPurpose(purpose);

        verification.setOtpHash(
                passwordEncoder.encode(otp));

        verification.setExpiresAt(
                now.plusSeconds(OTP_EXPIRY_SECONDS));

        verification.setAttempts(0);

        otpRepository.saveAndFlush(verification);

        emailService.sendOtpEmail(user.getEmail(), otp);
    }

    // Verify registered email
    @Transactional
    public boolean verifyEmailOtp(String email, String otp) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        Optional<User> optionalUser = userRepository.findByEmailForUpdate(normalizedEmail);

        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();

        if (user.getStatus() != UserStatus.ACTIVE) {
            return false;
        }

        boolean valid = verifyAndConsumeOtp(
                user,
                otp,
                OtpPurpose.EMAIL_VERIFICATION);

        if (!valid) {
            return false;
        }

        user.setEmailVerified(true);

        userRepository.save(user);

        return true;
    }

    // Validate and consume OTP inside the caller's transaction
    boolean verifyAndConsumeOtp(
            User user,
            String otp,
            OtpPurpose purpose) {

        Optional<OtpVerification> optionalOtp = otpRepository
                .findByUser_IdAndPurposeAndConsumedAtIsNull(
                        user.getId(),
                        purpose);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        OtpVerification verification = optionalOtp.get();

        Instant now = Instant.now();

        // Check expiry and attempt limit
        if (!now.isBefore(verification.getExpiresAt())
                || verification.getAttempts() >= MAX_ATTEMPTS) {

            verification.setConsumedAt(now);

            otpRepository.save(verification);

            return false;
        }

        // Check incorrect OTP
        if (!passwordEncoder.matches(
                otp,
                verification.getOtpHash())) {

            int attempts = verification.getAttempts() + 1;

            verification.setAttempts(attempts);

            if (attempts >= MAX_ATTEMPTS) {
                verification.setConsumedAt(now);
            }

            otpRepository.save(verification);

            return false;
        }

        // Successful verification
        verification.setConsumedAt(now);

        otpRepository.save(verification);

        return true;
    }
}