package com.giantwheel.api.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "Reset token is required") @Size(max = 255, message = "Invalid reset token") String resetToken,

        @NotBlank(message = "New password is required") @Size(min = 8, max = 64, message = "Password must contain 8 to 64 characters") String newPassword

) {
}