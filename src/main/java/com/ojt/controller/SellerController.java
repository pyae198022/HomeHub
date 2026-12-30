package com.ojt.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
// import com.ojt.enums.InquiryStatus;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.ChangePasswordRequest;
import com.ojt.dto.UpdateProfileRequest;
import com.ojt.model.Property;
import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.AdminDashboardService;
import com.ojt.services.ProfileService;
import com.ojt.services.PropertiesService;

@Controller
@RequestMapping("/seller")
public class SellerController {
    private final ProfileService profileService;
    private final PropertiesService propertiesService;
    private final AdminDashboardService adminDashboardService;

    public SellerController(PropertiesService propertiesService
                            ,ProfileService profileService
                            ,AdminDashboardService adminDashboardService){
        this.propertiesService = propertiesService;
        this.profileService = profileService;
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Long currentUserId = extractUserId(authentication);
        List<Property> properties = propertiesService.getLatestProperties(currentUserId);
        model.addAttribute("properties",properties);
        model.addAttribute("approvedCount",propertiesService.countApprovedProperties(currentUserId));
        model.addAttribute("pendingCount",propertiesService.countPendingProperties(currentUserId));
        model.addAttribute("inquiryCount",propertiesService.countInquiries(currentUserId));
        model.addAttribute("waitingInquiryCount",propertiesService.countWaitingInquiries(currentUserId));
        model.addAttribute("rentalApplicationCount", propertiesService.countRentalApplications(currentUserId));
        model.addAttribute("pendingRentalApplicationCount", propertiesService.countPendingRentalApplications(currentUserId));
        model.addAttribute("viewingweekCount",propertiesService.countViewingsThisWeek(currentUserId));
        model.addAttribute("viewingCount",propertiesService.countViewingsStatus(currentUserId));
        return "seller/dashboard";
    }

    @GetMapping("/inquiries")
    public String inquirie(){
        return "seller/inquirie";
    }

    @GetMapping("/applications")
    public String application() {
        return "seller/application";
    }

    @GetMapping("/viewings")
    public String viewAppoinments() {
        return "seller/viewAppoinment";
    }

    @GetMapping("/setting")
    public String settings(Authentication authentication, Model model) {
        Long UserId = extractUserId(authentication);
        User user = profileService.getProfile(UserId);
        AdminDashboardSummary summary = adminDashboardService.getDashboardSummary();
        model.addAttribute("adminEmail", user.getEmail());
        model.addAttribute("pendingBadge", summary.pendingCount());
        model.addAttribute("reportBadge", summary.openReportCount());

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
        return "admin/settings";
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        return null;
    }
}
