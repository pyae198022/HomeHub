package com.ojt.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;

@Controller
@RequestMapping("/")
public class HomeController {

    @GetMapping
    public String home(Authentication authentication, Model model) {
        populateAccountModel(authentication, model);
        return "buyer/dashboard";
    }

    @GetMapping({"buyer", "buyer/dashboard"})
    public String buyerDashboard(Authentication authentication, Model model) {
        populateAccountModel(authentication, model);
        return "buyer/dashboard";
    }

    private void populateAccountModel(Authentication authentication, Model model) {
        boolean isLoggedIn = authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());

        String userInitials = "";
        String userName = "";
        if (isLoggedIn) {
            if (authentication.getPrincipal() instanceof CustomUserDetails details) {
                User user = details.getUser();
                userName = (user.getFullName() != null && !user.getFullName().isBlank())
                        ? user.getFullName().trim()
                        : user.getEmail();
            } else {
                userName = authentication.getName();
            }
            userInitials = extractInitials(userName);
        }

        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("userInitials", userInitials);
        model.addAttribute("userName", userName);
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
