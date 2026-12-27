package com.ojt.dto;

import com.ojt.enums.UserRole;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RegistrationRoleValidator implements ConstraintValidator<RegistrationRole, UserRole> {

    @Override
    public boolean isValid(UserRole role, ConstraintValidatorContext context) {
        if (role == null) {
            return true;
        }
        return role == UserRole.BUYER || role == UserRole.SELLER;
    }
}
