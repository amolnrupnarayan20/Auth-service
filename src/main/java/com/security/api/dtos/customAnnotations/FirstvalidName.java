package com.security.api.dtos.customAnnotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;

@NotBlank
@Size(max = 50)
@Pattern(regexp = "^[A-Za-z][A-Za-z0-9]*$")
@ReportAsSingleViolation
@Target({ FIELD, PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
public @interface FirstvalidName {
    String message() default "First name must start with a letter and contain only letters or digits (max 50 characters)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
