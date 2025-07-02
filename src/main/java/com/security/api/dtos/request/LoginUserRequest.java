package com.security.api.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginUserRequest(
        @NotNull(message = "Please Enter Email.")
        @NotBlank(message = "Please Enter Email.")
        @Email(message = "Please provide valid email")
        String email,
        String password) {
}
