package com.giantwheel.api.modules.user.controller;

import com.giantwheel.api.modules.user.dto.UpdateProfileRequest;
import com.giantwheel.api.modules.user.dto.UserProfileResponse;
import com.giantwheel.api.modules.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return userService.getProfile(userId);
    }

    @PutMapping("/me")
    public UserProfileResponse updateCurrentUser(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateProfileRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        return userService.updateProfile(userId, request);
    }
}