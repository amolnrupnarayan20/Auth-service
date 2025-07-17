package com.security.api.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RoleRequest(
        @NotBlank(message = "Role is required")
        @NotNull(message="Role is required")
        @Size(min = 2,max = 20, message = "Name should have minimum 2 and maximum 20 letters")
        @Pattern(regexp = "^(?!_+$)(?=.*[a-zA-Z])[a-zA-Z_]+$", message = "Must include at least one letter; underscores are allowed but not alone")
        String name,

        @NotNull(message="Description is required")
        @NotBlank(message = "Description cannot be blank")
        String description,

        @NotNull(message = "Group Id cannot be blank or empty")
        Long groupId
) {
}
