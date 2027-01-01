package com.ojt.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestParam;

import com.ojt.enums.InquiryStatus;
import com.ojt.model.Inquiry;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.PropertiesService;
// import com.ojt.services.PropertyService;

@Controller
@RequestMapping("/seller/inquiries")
public class SellerInquiriesController {
    private final PropertiesService propertiesService;
    public SellerInquiriesController(PropertiesService propertiesService) {
        this.propertiesService = propertiesService;
    }

    @GetMapping
    public String inquirie(@RequestParam(required = false) InquiryStatus status,
                        @RequestParam(required = false) Long id,
                           Authentication authentication,
                           Model model) {
        Long currentUserId = extractUserId(authentication);
        List<Inquiry> currentSellerInquiries;

        if (status == null) {
            currentSellerInquiries = propertiesService.getInquiries(currentUserId);
        } else {
            currentSellerInquiries = propertiesService.getStatusInquiries(currentUserId, status);
        }
        Inquiry selectedInquiry = id == null
                ? (currentSellerInquiries.isEmpty() ? null : currentSellerInquiries.get(0))
                : propertiesService.getInquiryDetails(id, currentUserId).orElse(null);

        model.addAttribute("inquiries", currentSellerInquiries);
        model.addAttribute("selectedInquiry", selectedInquiry);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("waitingInquiryCount", propertiesService.countWaitingInquiries(currentUserId));
        model.addAttribute("RepliedInquiryCount", propertiesService.countRepliedInquiries(currentUserId));
        
        return "seller/inquirie";
    }


    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        throw new IllegalStateException("Authenticated user not found");
    }
}
