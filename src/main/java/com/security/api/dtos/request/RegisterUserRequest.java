package com.security.api.dtos.request;


import com.security.api.dtos.customAnnotations.FirstvalidName;
import com.security.api.dtos.customAnnotations.LastvalidName;
import jakarta.validation.constraints.*;

public record RegisterUserRequest(
        @FirstvalidName
        String firstName,

        @LastvalidName
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 100, message = "Email must be at most 100 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
                message = "Invalid email format for domain"
        )
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$#!%*?&])[A-Za-z\\d@$#!%*?&]+$",
                message = "Password must have uppercase, lowercase, number, and special character"
        )
        String password,

        @NotNull(message = "Role Id cannot be blank or empty")
        Long roleId,

        Long groupId,

        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Must be a valid 10-digit mobile number"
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

