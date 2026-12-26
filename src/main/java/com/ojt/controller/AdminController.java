package com.ojt.controller;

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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.UserRole;
import com.ojt.exception.EmailAlreadyExistsException;
import com.ojt.exception.InvalidPasswordException;
import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.AdminDashboardService;
import com.ojt.services.ProfileService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminDashboardService adminDashboardService;
    private final ProfileService profileService;
    private final SecurityContextRepository securityContextRepository;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        AdminDashboardSummary summary = adminDashboardService.getDashboardSummary();
        populateAdminInfo(authentication, model);
        model.addAttribute("summary", summary);
        return "admin/dashboard";
    }

    @GetMapping("/properties")
    public String allProperties(@RequestParam(required = false) PropertyApprovalStatus status,
            Authentication authentication, Model model) {
        populateAdminInfo(authentication, model);
        model.addAttribute("properties", adminDashboardService.getAllProperties(status));
        model.addAttribute("selectedStatus", status == null ? "ALL" : status.name());
        model.addAttribute("summary", adminDashboardService.getDashboardSummary());
        return "admin/properties";
    }

    @GetMapping("/users")
    public String allUsers(@RequestParam(required = false) UserRole role,
            Authentication authentication, Model model) {
        populateAdminInfo(authentication, model);
        model.addAttribute("users", adminDashboardService.getAllUsers(role));
        model.addAttribute("selectedRole", role == null ? "ALL" : role.name());
        model.addAttribute("summary", adminDashboardService.getDashboardSummary());
        return "admin/users";
    }

    @GetMapping("/settings")
    public String settings(Authentication authentication, Model model) {
        User admin = profileService.getProfile(requireAdminId(authentication));
        populateAdminInfo(authentication, model);
        if (!model.containsAttribute("updateProfileRequest")) {
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(admin.getFullName());
            profileForm.setPhone(admin.getPhone());
            profileForm.setEmail(admin.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
        }
        if (!model.containsAttribute("changePasswordRequest")) {
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        }
        return "admin/settings";
    }

    @PostMapping("/settings/update")
    public String updateSettings(
            @Valid @ModelAttribute("updateProfileRequest") UpdateProfileRequest request,
            BindingResult result,
            Authentication authentication,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long adminId = requireAdminId(authentication);
        if (result.hasErrors()) {
            populateSettingsModel(adminId, authentication, model);
            return "admin/settings";
        }

        try {
            User updated = profileService.updateProfile(adminId, request);
            refreshAuthentication(updated, servletRequest, servletResponse);
            redirectAttributes.addFlashAttribute("adminProfileSuccess", "Your admin details have been saved.");
            return "redirect:/admin/settings";
        } catch (EmailAlreadyExistsException ex) {
            result.rejectValue("email", "email.exists", ex.getMessage());
            populateSettingsModel(adminId, authentication, model);
            return "admin/settings";
        }
    }

    @PostMapping("/settings/password")
    public String changeAdminPassword(
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long adminId = requireAdminId(authentication);
        if (result.hasErrors()) {
            populateSettingsModel(adminId, authentication, model);
            return "admin/settings";
        }

        try {
            profileService.changePassword(adminId, request);
            redirectAttributes.addFlashAttribute("adminPasswordSuccess", "Your password has been updated.");
            return "redirect:/admin/settings";
        } catch (InvalidPasswordException ex) {
            result.rejectValue("currentPassword", "password.invalid", ex.getMessage());
            populateSettingsModel(adminId, authentication, model);
            return "admin/settings";
        }
    }

    @PostMapping("/properties/{id}/approve")
    public String approveProperty(@PathVariable Long id,
            @RequestParam(required = false) String from,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.approveProperty(id);
        redirectAttributes.addFlashAttribute("actionMessage", "Property approved and is now live.");
        return "properties".equals(from) ? "redirect:/admin/properties" : "redirect:/admin/dashboard";
    }

    @PostMapping("/properties/{id}/reject")
    public String rejectProperty(@PathVariable Long id,
            @RequestParam(required = false) String from,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.rejectProperty(id);
        redirectAttributes.addFlashAttribute("actionMessage", "Property listing rejected.");
        return "properties".equals(from) ? "redirect:/admin/properties" : "redirect:/admin/dashboard";
    }

    private void populateSettingsModel(Long adminId, Authentication authentication, Model model) {
        User admin = profileService.getProfile(adminId);
        populateAdminInfo(authentication, model);
        if (!model.containsAttribute("updateProfileRequest")) {
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(admin.getFullName());
            profileForm.setPhone(admin.getPhone());
            profileForm.setEmail(admin.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
        }
        if (!model.containsAttribute("changePasswordRequest")) {
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        }
    }

    private Long requireAdminId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        throw new IllegalStateException("Authenticated admin not found");
    }

    private void populateAdminInfo(Authentication authentication, Model model) {
        String adminName = "Site Administrator";
        String adminInitials = "SA";
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            User user = details.getUser();
            if (user.getFullName() != null && !user.getFullName().isBlank()) {
                adminName = user.getFullName().trim();
                adminInitials = extractInitials(adminName);
            }
        }
        model.addAttribute("adminName", adminName);
        model.addAttribute("adminInitials", adminInitials);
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

    private String extractInitials(String fullName) {
        String[] parts = fullName.trim().split("[\\s._-]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return fullName.substring(0, Math.min(2, fullName.length())).toUpperCase();
    }
}
