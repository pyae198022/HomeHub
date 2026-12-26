package com.ojt.controller;

import com.ojt.dto.PropertyForm;
import com.ojt.enums.UserRole;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import com.ojt.services.PropertyService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seller/properties")
public class SellerPropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;    // TODO: remove when login is ready

    public SellerPropertyController(PropertyService propertyService,
                                    UserRepository userRepository) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    // Makes ${seller} available in the page
    // TODO: replace with the logged-in seller when login is ready
    @ModelAttribute("seller")
    public User currentSeller() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.SELLER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No seller user found"));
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
