package com.security.api.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RoleRequest(
        @NotBlank(message = "Role is required")
        @NotNull(message="Role is required")
        @Pattern(regexp = "^(?!_+$)(?=.*[a-zA-Z])[a-zA-Z_]+$", message = "Must include at least one letter; underscores are allowed but not alone")  String name,

        @NotNull(message="Description is required")
        @NotBlank(message = "Description cannot be blank")
        String description
) {
}
