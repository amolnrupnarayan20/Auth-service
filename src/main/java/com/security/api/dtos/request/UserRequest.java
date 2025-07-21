package com.security.api.dtos.request;

import com.security.api.common.constants.RequestConstant;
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

        @NotBlank(message = RequestConstant.EMAIL_REQUIRED)
        @Email(message = RequestConstant.EMAIL_VALIDATION)
        @Size(max = 100, message = RequestConstant.EMAIL_SIZE)
         @Pattern(
                 regexp = RequestConstant.EMAIL_REGEX,
                 message = RequestConstant.EMAIL_REGEX_MESSAGE
         )
        String email,

        @NotNull(message = RequestConstant.ROLE_ID_NOT_BLANK)
        Long roleId,

        @Pattern(
                regexp = RequestConstant.PHONE_REGEX,
                message = RequestConstant.PHONE_REGEX_MESSAGE
        )
        String phoneNumber,

        @NotBlank(message = RequestConstant.COMPANY_NAME_REQUIRED)
        @Size(min = 2, max = 100, message = RequestConstant.COMPANY_NAME_SIZE)
        @Pattern(regexp = RequestConstant.COMPANY_NAME_REGEX, message = RequestConstant.COMPANY_NAME_REGEX_MESSAGE)
        String company,

        @NotBlank(message = RequestConstant.ADDRESS_REQUIRED)
        @Size(min = 5, max = 250, message = RequestConstant.ADDRESS_SIZE)
        @Pattern(
                regexp = RequestConstant.ADDRESS_REGEX,
                message = RequestConstant.ADDRESS_REGEX_MESSAGE
        )
        String address,
        @ValidCity
        String city,

        @Enumerated(EnumType.STRING)
         ApprovalStatus status
) {
}
