package com.ojt.controller;

import com.ojt.dto.PropertyForm;
import com.ojt.model.User;
import com.ojt.security.CustomUserDetails;
import com.ojt.services.PropertyService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seller/properties")
public class SellerPropertyController {

    private final PropertyService propertyService;

    public SellerPropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    // Logged-in seller, also available in the page as ${seller}
    @ModelAttribute("seller")
    public User currentSeller(@AuthenticationPrincipal CustomUserDetails principal) {
        return principal.getUser();
    }

    // Show the form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("propertyForm", new PropertyForm());
        return "seller/add-property";    // templates/seller/add-property.html
    }

    // Validate and save the form
    @PostMapping("/add")
    public String addProperty(@Valid @ModelAttribute("propertyForm") PropertyForm form,
                              BindingResult result,     // must come right after the @Valid parameter
                              @ModelAttribute(name = "seller", binding = false) User seller,
                              RedirectAttributes redirectAttributes) {

        // Show the form again with error messages
        if (result.hasErrors()) {
            return "seller/add-property";
        }

        propertyService.createProperty(form, seller);

        redirectAttributes.addFlashAttribute("successMessage",
                "Property submitted. Buyers can see it after admin approval.");

        // Redirect so a page refresh does not submit again
        return "redirect:/seller/properties/add";
    }
}
