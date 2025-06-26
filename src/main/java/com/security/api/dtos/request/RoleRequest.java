package com.security.api.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank(message = "Role is required")
        String name,

        String description
) {
}
