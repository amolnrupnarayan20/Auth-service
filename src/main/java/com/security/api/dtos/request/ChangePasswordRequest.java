package com.security.api.dtos.request;

import com.security.api.common.constants.RequestConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank
        String currentPassword,

        @NotBlank(message = RequestConstant.PASSWORD_REQUIRED)
        @Size(min = 8, max = 64, message = RequestConstant.PASSWORD_SIZE)
        @Pattern(
        regexp = RequestConstant.PASSWORD_REGEX,
        message = RequestConstant.PASSWORD_REGEX_MESSAGE
        )
        String newPassword,

        @NotBlank
         String confirmNewPassword
        ) {
}
