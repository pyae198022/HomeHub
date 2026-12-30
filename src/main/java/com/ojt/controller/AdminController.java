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
import com.ojt.dto.AdminPropertiesView;
import com.ojt.dto.AdminPropertyDetail;
import com.ojt.dto.AdminReportsView;
import com.ojt.dto.AdminUserDetail;
import com.ojt.dto.AdminUsersView;
import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.enums.UserStatus;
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
        populateAdminIdentity(authentication, model);
        model.addAttribute("summary", summary);
        model.addAttribute("pendingBadge", summary.pendingCount());
        model.addAttribute("reportBadge", summary.openReportCount());
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/properties")
    public String properties(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "") String q,
            Authentication authentication,
            Model model) {
        AdminPropertiesView view = adminDashboardService.getPropertiesView(status, q);
        populateAdminIdentity(authentication, model);
        model.addAttribute("view", view);
        model.addAttribute("pendingBadge", view.pendingCount());
        model.addAttribute("reportBadge", view.openReportCount());
        model.addAttribute("activeNav", "properties");
        return "admin/properties";
    }

    @GetMapping("/reports")
    public String reports(
            @RequestParam(defaultValue = "open") String status,
            Authentication authentication,
            Model model) {
        AdminReportsView view = adminDashboardService.getReportsView(status);
        populateAdminIdentity(authentication, model);
        model.addAttribute("view", view);
        model.addAttribute("pendingBadge", view.pendingBadge());
        model.addAttribute("reportBadge", view.openCount());
        model.addAttribute("activeNav", "reports");
        return "admin/reports";
    }

    @PostMapping("/reports/properties/{propertyId}/dismiss")
    public String dismissReports(
            @PathVariable Long propertyId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.dismissReportsForProperty(propertyId, extractAdminId(authentication));
        redirectAttributes.addFlashAttribute("actionMessage", "Report dismissed. The listing remains live.");
        return "redirect:/admin/reports";
    }

    @PostMapping("/reports/properties/{propertyId}/remove")
    public String removeReportedProperty(
            @PathVariable Long propertyId,
            @RequestParam(required = false) String reason,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.removeReportedProperty(propertyId, extractAdminId(authentication), reason);
        redirectAttributes.addFlashAttribute("actionMessage", "Listing removed and hidden from buyers.");
        return "redirect:/admin/reports";
    }

    @GetMapping("/users")
    public String users(
            @RequestParam(defaultValue = "all") String filter,
            @RequestParam(defaultValue = "") String q,
            Authentication authentication,
            Model model) {
        Long currentAdminId = extractAdminId(authentication);
        AdminUsersView view = adminDashboardService.getUsersView(filter, q, currentAdminId);
        populateAdminIdentity(authentication, model);
        model.addAttribute("view", view);
        model.addAttribute("pendingBadge", view.pendingCount());
        model.addAttribute("reportBadge", view.openReportCount());
        model.addAttribute("activeNav", "users");
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetail(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {
        Long currentAdminId = extractAdminId(authentication);
        AdminUserDetail detail = adminDashboardService.getUserDetail(id);
        AdminDashboardSummary summary = adminDashboardService.getDashboardSummary();
        populateAdminIdentity(authentication, model);
        model.addAttribute("detail", detail);
        model.addAttribute("isSelf", currentAdminId != null && currentAdminId.equals(id));
        model.addAttribute("pendingBadge", summary.pendingCount());
        model.addAttribute("reportBadge", summary.openReportCount());
        model.addAttribute("activeNav", "users");
        return "admin/user-detail";
    }

    @GetMapping("/properties/{id}")
    public String propertyDetail(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {
        AdminPropertyDetail detail = adminDashboardService.getPropertyDetail(id);
        AdminDashboardSummary summary = adminDashboardService.getDashboardSummary();
        populateAdminIdentity(authentication, model);

        StringBuilder addressBuilder = new StringBuilder();
        if (!detail.address().isBlank()) addressBuilder.append(detail.address());
        if (!detail.township().isBlank()) {
            if (!addressBuilder.isEmpty()) addressBuilder.append(", ");
            addressBuilder.append(detail.township()).append(" Township");
        }
        if (!detail.region().isBlank()) {
            if (!addressBuilder.isEmpty()) addressBuilder.append(", ");
            addressBuilder.append(detail.region());
        } else if (!detail.city().isBlank()) {
            if (!addressBuilder.isEmpty()) addressBuilder.append(", ");
            addressBuilder.append(detail.city());
        }

        String typeSummary = detail.propertyType();
        if (!"Land".equalsIgnoreCase(detail.propertyType())) {
            int beds = detail.bedrooms() != null ? detail.bedrooms() : 0;
            int baths = detail.bathrooms() != null ? detail.bathrooms() : 0;
            typeSummary = typeSummary + " · " + beds + " bed · " + baths + " bath";
        }
        if (!"—".equals(detail.areaSqft())) {
            typeSummary = typeSummary + " · " + detail.areaSqft();
        }

        String sellerSummary = detail.sellerName();
        if (detail.sellerId() != null) {
            AdminUserDetail sellerDetail = adminDashboardService.getUserDetail(detail.sellerId());
            long count = sellerDetail.propertyCount();
            sellerSummary = detail.sellerName() + " · " + count + (count == 1 ? " property" : " properties")
                    + " · " + sellerDetail.joinedLabel().toLowerCase(java.util.Locale.ENGLISH);
        }

        String lowerType = detail.propertyType() != null ? detail.propertyType().toLowerCase(java.util.Locale.ROOT) : "";
        String thumbType = lowerType.contains("commercial") ? "commercial"
                : lowerType.contains("land") ? "land"
                : (lowerType.contains("apartment") || lowerType.contains("condo")) ? "apartment"
                : "townhouse";

        model.addAttribute("detail", detail);
        model.addAttribute("fullAddress", addressBuilder.toString());
        model.addAttribute("typeSummary", typeSummary);
        model.addAttribute("sellerSummary", sellerSummary);
        model.addAttribute("thumbType", thumbType);
        model.addAttribute("pendingBadge", summary.pendingCount());
        model.addAttribute("reportBadge", summary.openReportCount());
        model.addAttribute("activeNav", "properties");
        return "admin/property-detail";
    }

    @PostMapping("/properties/{id}/approve")
    public String approveProperty(
            @PathVariable Long id,
            @RequestParam(defaultValue = "dashboard") String redirectTo,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.approveProperty(id, extractAdminId(authentication));
        redirectAttributes.addFlashAttribute("actionMessage", "Property approved and is now live.");
        if ("detail".equals(redirectTo)) return "redirect:/admin/properties/" + id;
        return "properties".equals(redirectTo) ? "redirect:/admin/properties" : "redirect:/admin/dashboard";
    }

    @PostMapping("/properties/{id}/reject")
    public String rejectProperty(
            @PathVariable Long id,
            @RequestParam(defaultValue = "dashboard") String redirectTo,
            @RequestParam(required = false) String reasonCategory,
            @RequestParam(required = false) String reason,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        String combinedReason;
        if (reasonCategory != null && !reasonCategory.isBlank() && reason != null && !reason.isBlank()) {
            combinedReason = reasonCategory.trim() + ": " + reason.trim();
        } else if (reason != null && !reason.isBlank()) {
            combinedReason = reason.trim();
        } else if (reasonCategory != null && !reasonCategory.isBlank()) {
            combinedReason = reasonCategory.trim();
        } else {
            combinedReason = null;
        }
        adminDashboardService.rejectProperty(id, extractAdminId(authentication), combinedReason);
        redirectAttributes.addFlashAttribute("actionMessage", "Property listing rejected.");
        if ("detail".equals(redirectTo)) return "redirect:/admin/properties/" + id;
        return "properties".equals(redirectTo) ? "redirect:/admin/properties" : "redirect:/admin/dashboard";
    }

    @PostMapping("/users/{id}/suspend")
    public String suspendUser(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @RequestParam(defaultValue = "users") String from,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.updateUserStatus(id, extractAdminId(authentication), UserStatus.SUSPENDED, reason);
        redirectAttributes.addFlashAttribute("actionMessage", "User account suspended.");
        return "user-detail".equals(from) ? "redirect:/admin/users/" + id : "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/reactivate")
    public String reactivateUser(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @RequestParam(defaultValue = "users") String from,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        String finalReason = (reason == null || reason.isBlank()) ? "Reactivated by admin" : reason;
        adminDashboardService.updateUserStatus(id, extractAdminId(authentication), UserStatus.ACTIVE, finalReason);
        redirectAttributes.addFlashAttribute("actionMessage", "User account reactivated.");
        return "user-detail".equals(from) ? "redirect:/admin/users/" + id : "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/deactivate")
    public String deactivateUser(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @RequestParam(defaultValue = "users") String from,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        adminDashboardService.updateUserStatus(id, extractAdminId(authentication), UserStatus.DEACTIVATED, reason);
        redirectAttributes.addFlashAttribute("actionMessage", "User account deactivated.");
        return "user-detail".equals(from) ? "redirect:/admin/users/" + id : "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/restrict")
    public String restrictUser(
            @PathVariable Long id,
            @RequestParam(defaultValue = "SUSPENDED") String action,
            @RequestParam(required = false) String reason,
            @RequestParam(defaultValue = "users") String from,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        UserStatus targetStatus = "DEACTIVATED".equalsIgnoreCase(action)
                ? UserStatus.DEACTIVATED
                : UserStatus.SUSPENDED;
        adminDashboardService.updateUserStatus(id, extractAdminId(authentication), targetStatus, reason);
        String msg = targetStatus == UserStatus.DEACTIVATED
                ? "User account deactivated."
                : "User account suspended.";
        redirectAttributes.addFlashAttribute("actionMessage", msg);
        return "user-detail".equals(from) ? "redirect:/admin/users/" + id : "redirect:/admin/users";
    }

    @GetMapping("/settings")
    public String settings(Authentication authentication, Model model) {
        Long adminId = extractAdminId(authentication);
        User admin = profileService.getProfile(adminId);
        AdminDashboardSummary summary = adminDashboardService.getDashboardSummary();
        populateAdminIdentity(authentication, model);
        model.addAttribute("adminEmail", admin.getEmail());
        model.addAttribute("pendingBadge", summary.pendingCount());
        model.addAttribute("reportBadge", summary.openReportCount());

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
        Long adminId = extractAdminId(authentication);
        if (result.hasErrors()) {
            populateAdminIdentity(authentication, model);
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
            return "admin/settings";
        }
        try {
            User updated = profileService.updateProfile(adminId, request);
            refreshAuthentication(updated, servletRequest, servletResponse);
            redirectAttributes.addFlashAttribute("adminProfileSuccess", "Your admin details have been saved.");
            return "redirect:/admin/settings";
        } catch (EmailAlreadyExistsException ex) {
            result.rejectValue("email", "email.exists", ex.getMessage());
            populateAdminIdentity(authentication, model);
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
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
        Long adminId = extractAdminId(authentication);
        if (result.hasErrors()) {
            User admin = profileService.getProfile(adminId);
            populateAdminIdentity(authentication, model);
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(admin.getFullName());
            profileForm.setPhone(admin.getPhone());
            profileForm.setEmail(admin.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
            return "admin/settings";
        }
        try {
            profileService.changePassword(adminId, request);
            redirectAttributes.addFlashAttribute("adminPasswordSuccess", "Your password has been updated.");
            return "redirect:/admin/settings";
        } catch (InvalidPasswordException ex) {
            result.rejectValue("currentPassword", "password.invalid", ex.getMessage());
            User admin = profileService.getProfile(adminId);
            populateAdminIdentity(authentication, model);
            UpdateProfileRequest profileForm = new UpdateProfileRequest();
            profileForm.setFullName(admin.getFullName());
            profileForm.setPhone(admin.getPhone());
            profileForm.setEmail(admin.getEmail());
            model.addAttribute("updateProfileRequest", profileForm);
            return "admin/settings";
        }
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

    private Long extractAdminId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        return null;
    }

    private void populateAdminIdentity(Authentication authentication, Model model) {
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

    private String extractInitials(String fullName) {
        String[] parts = fullName.trim().split("[\\s._-]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return fullName.substring(0, Math.min(2, fullName.length())).toUpperCase();
    }
}
