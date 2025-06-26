package com.security.api.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must be at most 50 characters")
        @Pattern(regexp = "^[^0-9][\\w ]*$",message = "Firstname should not start with digits")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Pattern(regexp = "^[^0-9][\\w ]*$",message = "Lastname should not start with digits")
        @Size(max = 50, message = "Last name must be at most 50 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @NotBlank(message = "Password is required")
        String password,
        Long roleId,

        String phoneNumber,
        String company,
        String address,
        String city
) {
}
