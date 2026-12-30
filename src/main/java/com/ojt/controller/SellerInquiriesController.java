package com.ojt.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ojt.model.Inquiry;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.PropertiesService;
import com.ojt.services.PropertyService;

@Controller
@RequestMapping("/seller/inquiries")
public class SellerInquiriesController {
    private final PropertiesService propertiesService;
    public SellerInquiriesController(PropertiesService propertiesService) {
        this.propertiesService = propertiesService;
    }

    @GetMapping
    public String inquirie(Authentication authentication, Model model){
    Long currentUserId = extractUserId(authentication);
    List<Inquiry> waitingInquiries = propertiesService.getWaitingInquiries(currentUserId);
    model.addAttribute("waitingInquiries", waitingInquiries);
    model.addAttribute("selectedInquiry",
            waitingInquiries.isEmpty() ? null : waitingInquiries.get(0));
    return "seller/inquirie";
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUser().getUserId();
        }
        throw new IllegalStateException("Authenticated user not found");
    }
}
