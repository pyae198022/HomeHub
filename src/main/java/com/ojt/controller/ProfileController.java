package com.ojt.controller;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.enums.UserRole;
import com.ojt.exception.EmailAlreadyExistsException;
import com.ojt.exception.InvalidPasswordException;
import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.ProfileService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private static final DateTimeFormatter MEMBER_SINCE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private final ProfileService profileService;
    private final SecurityContextRepository securityContextRepository;

    @GetMapping
    public String profilePage(Authentication authentication, Model model) {
        Long userId = requireUserId(authentication);
        User user = profileService.getProfile(userId);

        if (!model.containsAttribute("updateProfileRequest")) {
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(user.getFullName());
            profileForm.setPhone(user.getPhone());
            profileForm.setEmail(user.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
        }
        if (!model.containsAttribute("changePasswordRequest")) {
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        }

        populateViewModel(user, model);
        return "profile/index";
    }

    @PostMapping("/update")
    public String updateProfile(
            @Valid @ModelAttribute("updateProfileRequest") UpdateProfileRequest request,
            BindingResult result,
            Authentication authentication,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = requireUserId(authentication);
        if (result.hasErrors()) {
            User currentUser = profileService.getProfile(userId);
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
            populateViewModel(currentUser, model);
            return "profile/index";
        }

        try {
            User updated = profileService.updateProfile(userId, request);
            refreshAuthentication(updated, servletRequest, servletResponse);
            redirectAttributes.addFlashAttribute("profileSuccess", "Your personal details have been saved.");
            return "redirect:/profile";
        } catch (EmailAlreadyExistsException ex) {
            result.rejectValue("email", "email.exists", ex.getMessage());
            User currentUser = profileService.getProfile(userId);
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
            populateViewModel(currentUser, model);
            return "profile/index";
        }
    }

    @PostMapping("/password")
    public String changePassword(
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = requireUserId(authentication);
        if (result.hasErrors()) {
            User currentUser = profileService.getProfile(userId);
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(currentUser.getFullName());
            profileForm.setPhone(currentUser.getPhone());
            profileForm.setEmail(currentUser.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
            populateViewModel(currentUser, model);
            return "profile/index";
        }

        try {
            profileService.changePassword(userId, request);
            redirectAttributes.addFlashAttribute("passwordSuccess", "Your password has been updated.");
            return "redirect:/profile";
        } catch (InvalidPasswordException ex) {
            result.rejectValue("currentPassword", "password.invalid", ex.getMessage());
            User currentUser = profileService.getProfile(userId);
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(currentUser.getFullName());
            profileForm.setPhone(currentUser.getPhone());
            profileForm.setEmail(currentUser.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
            populateViewModel(currentUser, model);
            return "profile/index";
        }
    }

    private Long requireUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        throw new IllegalStateException("Authenticated user not found");
    }

    private void refreshAuthentication(User updatedUser,
            HttpServletRequest request,
            HttpServletResponse response) {
        CustomUserDetails newDetails = new CustomUserDetails(updatedUser);
        Authentication newAuth = UsernamePasswordAuthenticationToken.authenticated(
                newDetails, null, newDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(newAuth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    private void populateViewModel(User user, Model model) {
        String displayName = (user.getFullName() != null && !user.getFullName().isBlank())
                ? user.getFullName().trim()
                : user.getEmail();
        model.addAttribute("profileUser", user);
        model.addAttribute("userName", displayName);
        model.addAttribute("userInitials", extractInitials(displayName));
        model.addAttribute("roleLabel", formatRole(user.getRole()));
        model.addAttribute("homeUrl", user.getRole() == UserRole.ADMIN ? "/admin/dashboard" : "/buyer");
        model.addAttribute("memberSince", user.getCreatedAt() != null
                ? "Member since " + user.getCreatedAt().format(MEMBER_SINCE_FORMAT)
                : "");
    }

    private String formatRole(UserRole role) {
        if (role == null) {
            return "Member";
        }
        return switch (role) {
            case BUYER -> "Buyer / Tenant";
            case SELLER -> "Seller";
            case ADMIN -> "Admin";
        };
    }

    private String extractInitials(String nameOrEmail) {
        if (nameOrEmail == null || nameOrEmail.isBlank()) {
            return "U";
        }
        String clean = nameOrEmail.trim();
        int atIdx = clean.indexOf('@');
        String base = atIdx > 0 ? clean.substring(0, atIdx) : clean;
        String[] parts = base.split("[\\s._-]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return base.substring(0, Math.min(2, base.length())).toUpperCase();
    }
}
