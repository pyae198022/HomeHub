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
import com.ojt.model.Property;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/seller/properties")
public class SellerPropertyController {

    private final PropertyService propertyService;

    public SellerPropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

        // Show my properties:  GET /seller/properties?type=RENT&keyword=bahan
    @GetMapping
    public String myProperties(@AuthenticationPrincipal CustomUserDetails loginUser,
                               @RequestParam(defaultValue = "ALL") String type,
                               @RequestParam(defaultValue = "") String keyword,
                               Model model) {

        // 1. Who is logged in?
        User seller = loginUser.getUser();

        // 2. Get this seller's properties (filtered by tab and search)
        List<Property> properties = propertyService.getMyProperties(seller, type, keyword);

        // 3. Send everything the page needs
        model.addAttribute("seller", seller);
        model.addAttribute("properties", properties);
        model.addAttribute("type", type);
        model.addAttribute("keyword", keyword);
        model.addAttribute("allCount", propertyService.countMyProperties(seller, "ALL"));
        model.addAttribute("saleCount", propertyService.countMyProperties(seller, "SALE"));
        model.addAttribute("rentCount", propertyService.countMyProperties(seller, "RENT"));

        return "seller/my-properties";    // templates/seller/my-properties.html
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

        // 3. Go to My listings with a success message
        redirectAttributes.addFlashAttribute("successMessage",
                "Property submitted. Buyers can see it after admin approval.");
        return "redirect:/seller/properties";
    }
}
