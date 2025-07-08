package com.security.api.dtos.request;

import com.security.api.dtos.customAnnotations.FirstvalidName;
import com.security.api.dtos.customAnnotations.LastvalidName;
import com.security.api.dtos.customAnnotations.ValidCity;
import com.security.api.entity.ApprovalStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;

public record UserRequest(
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

        @NotNull(message = "Role Id cannot be blank or empty")
        Long roleId,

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
        @ValidCity
        String city,

        @Enumerated(EnumType.STRING)
         ApprovalStatus approved
) {
}
