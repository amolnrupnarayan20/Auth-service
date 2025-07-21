package com.security.api.dtos.request;

import com.security.api.common.constants.RequestConstant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GroupRequest(
        @NotBlank(message = RequestConstant.GROUP_REQUIRED)
        @NotNull(message = RequestConstant.GROUP_REQUIRED)
        @Size(min = 2,max = 20, message = RequestConstant.GROUP_SIZE)
        @Pattern(regexp = RequestConstant.GROUP_REGEX, message = RequestConstant.GROUP_REGEX_MESSAGE)
        String name,

        @NotNull(message= RequestConstant.GROUP_DESCRIPTION_REQUIRED)
        @NotBlank(message = RequestConstant.GROUP_DESCRIPTION_REQUIRED)
        String description
) {
}
