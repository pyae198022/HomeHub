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

@Controller                              // HTML page ပြန်ပေးတဲ့ controller
@RequestMapping("/seller/properties")    // URL အားလုံး /seller/properties နဲ့ စမယ်
public class SellerPropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;    // TODO: login ပြီးရင် ဖြုတ်

    public SellerPropertyController(PropertyService propertyService, UserRepository userRepository) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    // ① Form ကို ပြ:  GET http://localhost:8080/seller/properties/add
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("propertyForm", new PropertyForm());   // form အလွတ် တစ်ခု ပေး
        return "seller/add-property";    // templates/seller/add-property.html ကို ပြ
    }

    // ② Form ကို လက်ခံပြီး သိမ်း:  POST http://localhost:8080/seller/properties/add
    @PostMapping("/add")
    public String addProperty(@Valid @ModelAttribute("propertyForm") PropertyForm form,
                              BindingResult result,     // ⚠️ @Valid parameter ရဲ့ နောက်မှာ ချက်ချင်း ရှိရမယ်
                              RedirectAttributes redirectAttributes) {

        // စစ်ဆေးမှု မအောင်ရင် form ကို error message တွေနဲ့ ပြန်ပြ
        if (result.hasErrors()) {
            return "seller/add-property";
        }

        // TODO: Pyae Sone ရဲ့ login ပြီးရင် login ဝင်ထားတဲ့ seller နဲ့ အစားထိုး
        User seller = userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.SELLER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Seller user မရှိသေးပါ"));

        propertyService.createProperty(form, seller);

        redirectAttributes.addFlashAttribute("successMessage",
                "Property တင်ပြီးပါပြီ။ Admin စစ်ဆေးပြီးမှ Buyer တွေ မြင်ရပါမယ်။");

        // Redirect: Refresh နှိပ်ရင် property ထပ်မတင်မိအောင်
        return "redirect:/seller/properties/add";
    }
}