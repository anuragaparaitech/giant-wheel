package com.giantwheel.api.modules.auth.dto;

public record ResetTokenResponse(

        String message,
        String resetToken,
        long expiresInSeconds

) {
}