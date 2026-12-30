package com.ojt.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RegistrationRoleValidator.class)
public @interface RegistrationRole {

    String message() default "Only BUYER or SELLER roles are allowed for registration";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

