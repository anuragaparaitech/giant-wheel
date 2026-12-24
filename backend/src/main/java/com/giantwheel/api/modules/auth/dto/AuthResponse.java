package com.giantwheel.api.modules.auth.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class AuthResponse {

    private String message;

    private Long userId;

    private String fullName;

    private String email;

    private String role;

    private String token;

    private String tokenType;
}