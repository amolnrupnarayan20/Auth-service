package com.security.api.dtos.request;

import com.security.api.common.constants.RequestConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RoleRequest(
        @NotBlank(message = RequestConstant.ROLE_REQUIRED)
        @NotNull(message= RequestConstant.ROLE_REQUIRED)
        @Size(min = 2,max = 20, message = RequestConstant.ROLE_SIZE)
        @Pattern(regexp = RequestConstant.ROLE_REGEX, message = RequestConstant.ROLE_REGEX_MESSAGE)
        String name,

        @NotNull(message=RequestConstant.ROLE_DESCRIPTION_REQUIRED)
        @NotBlank(message = RequestConstant.ROLE_DESCRIPTION_REQUIRED)
        String description,

        Long groupId
) {
}
