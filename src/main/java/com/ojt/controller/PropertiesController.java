package com.ojt.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.ojt.model.Property;
import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;
// import com.ojt.repo.PropertyRepository;
import com.ojt.services.PropertiesService;
// import org.springframework.web.bind.annotation.RequestParam;


@RequestMapping("/property")
@Controller
public class PropertiesController {

    private final PropertiesService propertiesService;

    public PropertiesController(PropertiesService propertiesService) {
        this.propertiesService = propertiesService;
    }
    
    @GetMapping("/details/{id}")
    public String propertiesDetail(@PathVariable Long id, Authentication authentication, Model model) {
        String sellerInitial = "";
        populateAccountModel(authentication, model);
        List<Property> properties = propertiesService.findPropertyById(id);
        if (properties.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Property property = properties.get(0);
        User Seller = property.getSeller();
        sellerInitial = extractInitials(Seller.getFullName());
        model.addAttribute("property", property);
        model.addAttribute("seller", Seller);
        model.addAttribute("sellerInitial", sellerInitial);
        return "public/propertiesDetails";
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
