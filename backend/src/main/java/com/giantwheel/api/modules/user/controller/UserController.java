package com.giantwheel.api.modules.user.controller;

import com.giantwheel.api.common.exception.UnauthorizedException;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.entity.UserStatus;
import com.giantwheel.api.modules.user.repository.UserRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new UnauthorizedException("Invalid account")
                );

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException(
                    "Account is not active"
            );
        }

        return Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole().name(),
                "status", user.getStatus().name()
        );
    }
}