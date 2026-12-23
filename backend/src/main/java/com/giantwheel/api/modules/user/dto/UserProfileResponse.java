package com.giantwheel.api.modules.user.dto;

public record UserProfileResponse(

        Long id,
        String fullName,
        String email,
        String phone,
        String luckyColor,
        String role,
        String status

) {
}