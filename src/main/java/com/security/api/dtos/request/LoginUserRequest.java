package com.security.api.dtos.request;

import com.security.api.common.constants.RequestConstant;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginUserRequest(
        @NotNull(message = RequestConstant.EMAIL_REQUIRED)
        @NotBlank(message = RequestConstant.EMAIL_REQUIRED)
        @Email(message = RequestConstant.EMAIL_VALIDATION)
        String email,
        String password) {
}
