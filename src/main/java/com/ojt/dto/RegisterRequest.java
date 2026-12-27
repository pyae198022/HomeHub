package com.ojt.dto;

import com.ojt.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registration form payload.
 *
 * <p>Validation is enforced by Jakarta Bean Validation before the data
 * reaches the service layer. The service layer also re-checks the security
 * critical rules so callers cannot bypass form validation.
 */
@Getter
@Setter
@NoArgsConstructor
@PasswordsMatch
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(?:\\+?959\\d{8,10}|09\\d{8,10}|0\\d{7,10}|\\+[1-9]\\d{7,14})$",
            message = "Phone number must be a valid Myanmar or international number"
    )
    private String phone;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    @NotNull(message = "Role is required")
    @RegistrationRole
    private UserRole role;
}
