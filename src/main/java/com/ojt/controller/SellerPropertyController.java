package com.ojt.controller;

import com.ojt.dto.PropertyForm;
import com.ojt.enums.UserRole;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import com.ojt.services.ImageStorageService;
import com.ojt.services.PropertyService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller                              // HTML page ပြန်ပေးတဲ့ controller
@RequestMapping("/seller/properties")    // URL အားလုံး /seller/properties နဲ့ စမယ်
public class SellerPropertyController {

    private static final int MAX_PHOTOS = 10;

    private final PropertyService propertyService;
    private final ImageStorageService imageStorageService;
    private final UserRepository userRepository;    // TODO: login ပြီးရင် ဖြုတ်

    public SellerPropertyController(PropertyService propertyService,
                                    ImageStorageService imageStorageService,
                                    UserRepository userRepository) {
        this.propertyService = propertyService;
        this.imageStorageService = imageStorageService;
        this.userRepository = userRepository;
    }

    // Page တိုင်းမှာ ${seller} သုံးလို့ရအောင် ထည့်ပေး
    // TODO: Pyae Sone ရဲ့ login ပြီးရင် login ဝင်ထားတဲ့ seller နဲ့ အစားထိုး
    @ModelAttribute("seller")
    public User currentSeller() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.SELLER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Seller user မရှိသေးပါ"));
    }

    // ① Form ကို ပြ:  GET http://localhost:8080/seller/properties/add
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("propertyForm", new PropertyForm());
        return "seller/add-property";    // templates/seller/add-property.html
    }

    // ② Form ကို လက်ခံပြီး သိမ်း:  POST http://localhost:8080/seller/properties/add
    @PostMapping("/add")
    public String addProperty(@Valid @ModelAttribute("propertyForm") PropertyForm form,
                              BindingResult result,     // ⚠️ @Valid parameter ရဲ့ နောက်မှာ ချက်ချင်း ရှိရမယ်
                              @ModelAttribute(name = "seller", binding = false) User seller,
                              RedirectAttributes redirectAttributes) {

        checkPhotos(form, result);

        // စစ်ဆေးမှု မအောင်ရင် form ကို error message တွေနဲ့ ပြန်ပြ
        if (result.hasErrors()) {
            return "seller/add-property";
        }

        propertyService.createProperty(form, seller);

        redirectAttributes.addFlashAttribute("successMessage",
                "Property တင်ပြီးပါပြီ။ Admin စစ်ဆေးပြီးမှ Buyer တွေ မြင်ရပါမယ်။");

        // Redirect: Refresh နှိပ်ရင် property ထပ်မတင်မိအောင်
        return "redirect:/seller/properties/add";
    }

    private void checkPhotos(PropertyForm form, BindingResult result) {
        // ပုံမရွေးရင် browser က file အလွတ်တစ်ခု ပို့တတ်လို့ ဖယ်ထုတ်
        List<MultipartFile> photos = form.getPhotos().stream()
                .filter(photo -> !photo.isEmpty())
                .toList();
        form.setPhotos(photos);

        if (photos.size() > MAX_PHOTOS) {
            result.rejectValue("photos", "photos.tooMany", "ပုံ 10 ပုံထက် မကျော်ရပါ");
        } else if (!photos.stream().allMatch(imageStorageService::isJpgOrPng)) {
            result.rejectValue("photos", "photos.type", "JPG သို့မဟုတ် PNG ပုံသာ တင်နိုင်ပါတယ်");
        }
    }
}
