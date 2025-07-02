package com.security.api.dtos.request;


import jakarta.validation.constraints.*;

public record RegisterUserRequest(
        @Size(max = 50, message = "First name must be at most 50 characters")
        @NotNull(message = "First Name cannot be blank or empty")
        @NotBlank(message = "First Name cannot be blank or empty")
        @Pattern(
                regexp = "^[A-Za-z][A-Za-z0-9]*$",
                message = "First Name must start with a letter and contain only letters or digits (no special characters)"
        )
        String firstName,

        @NotBlank(message = "Last Name cannot be blank or empty")
        @NotNull(message = "Last Name cannot be blank or empty")
        @Pattern(
                regexp = "^[A-Za-z][A-Za-z0-9]*$",
                message = "Last Name must start with a letter and contain only letters or digits (no special characters)"
        )  @Size(max = 50, message = "Last name must be at most 50 characters")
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
        @NotBlank(message = "Role Id cannot be blank or empty")
        @NotNull(message = "Role Id cannot be blank or empty")
        @Pattern(regexp = "^[0-9]+$", message = "Role ID must contain digits only")
        Long roleId,

        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Must be a valid 10-digit Indian mobile number (digits only, no letters, spaces, or special characters)"
        )
        String phoneNumber,

        @NotBlank(message = "Company name is required")
        @Size(min = 2, max = 100, message = "Company name must be between 2 and 100 characters")
        @Pattern(regexp = "^[A-Za-z0-9 &\\-'.]+$", message = "Company name can include letters, numbers, spaces, and - & ' . characters only")
        String company,

        @NotBlank(message = "Address is required")
        @Size(min = 5, max = 250, message = "Address must be between 5 and 250 characters")
        @Pattern(
                regexp = "^[A-Za-z0-9 ,#'./\\-\\n]+$",
                message = "Address can include letters, numbers, spaces, and , # ' . / - characters only"
        )
        String address,
        @NotBlank(message = "City name is required")
        @Size(min = 2, max = 100, message = "City name must be between 2 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s-][A-Za-z]+)*$",
                message = "City name can contain only letters, spaces, and hyphens (no digits or special characters)"
        )
        String city
) {
}

