package com.giantwheel.api.modules.auth.service;

import com.giantwheel.api.common.exception.BadRequestException;
import com.giantwheel.api.common.exception.DuplicateResourceException;
import com.giantwheel.api.common.exception.UnauthorizedException;
import com.giantwheel.api.common.security.JwtService;

import com.giantwheel.api.modules.auth.dto.AuthResponse;
import com.giantwheel.api.modules.auth.dto.LoginRequest;
import com.giantwheel.api.modules.auth.dto.RegisterRequest;

import com.giantwheel.api.modules.user.entity.Role;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.entity.UserStatus;
import com.giantwheel.api.modules.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Registration
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String fullName = request.getFullName().trim();

        if (fullName.length() < 2) {
            throw new BadRequestException(
                    "Invalid full name"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password exceeds 72 bytes"
            );
        }

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }

        if (request.getPhone() != null &&
                userRepository.existsByPhone(request.getPhone())) {

            throw new DuplicateResourceException(
                    "Phone number already registered"
            );
        }

        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(request.getPhone());

        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.saveAndFlush(user);

        return generateAuthResponse(
                savedUser,
                "Registration successful"
        );
    }

    // Login
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UnauthorizedException(
                        "Invalid email or password"
                    )
                );

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72 ||
                !passwordEncoder.matches(
                    request.getPassword(),
                    user.getPasswordHash())) {

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new UnauthorizedException(
                    "Account is not active"
            );
        }

        return generateAuthResponse(
                user,
                "Login successful"
        );
    }

    // Generate authentication response
    private AuthResponse generateAuthResponse(
            User user,
            String message) {

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                message,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                token,
                "Bearer"
        );
    }
}