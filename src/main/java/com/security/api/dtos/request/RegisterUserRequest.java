package com.security.api.dtos.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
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
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
                message = "Password must include upper & lowercase letters, a digit, and a special character"
        )
        String password,
        Long roleId,

        String phoneNumber,
        String company,
        String address,
        String city
) {
}

