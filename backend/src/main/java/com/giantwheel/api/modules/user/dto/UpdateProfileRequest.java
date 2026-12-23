package com.giantwheel.api.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name cannot exceed 100 characters")
        String fullName,

        @Pattern(
            regexp = "^[0-9]{10}$",
            message = "Phone number must contain exactly 10 digits"
        )
        String phone,

        @Pattern(
            regexp = "^#[0-9A-Fa-f]{6}$",
            message = "Lucky color must be a valid HEX color code"
        )
        String luckyColor

) {
}