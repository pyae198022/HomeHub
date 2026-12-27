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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seller/properties")
public class SellerPropertyController {

    private final PropertyService propertyService;

    public SellerPropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping("/list")
    public String list(){
        return "seller/propertyList";
    }

    // Show the empty form
    @GetMapping("/add")
    public String showAddForm(@AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        model.addAttribute("seller", loginUser.getUser());
        model.addAttribute("propertyForm", new PropertyForm());
        return "seller/add-property";
    }

    // Check the form and save the property
    @PostMapping("/add")
    public String addProperty(@AuthenticationPrincipal CustomUserDetails loginUser,
                              @Valid @ModelAttribute("propertyForm") PropertyForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        User seller = loginUser.getUser();

        // 1. If the form has errors, show it again
        if (result.hasErrors()) {
            model.addAttribute("seller", seller);
            return "seller/add-property";
        }

        // 2. Save the property
        propertyService.createProperty(form, seller);

        // 3. Go back to the empty form with a success message
        redirectAttributes.addFlashAttribute("successMessage",
                "Property submitted. Buyers can see it after admin approval.");
        return "redirect:/seller/properties/add";
    }
}
