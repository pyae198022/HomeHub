package com.ojt.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class PropertyForm {

    @NotNull(message = "RENT သို့မဟုတ် SALE ရွေးပါ")
    @Pattern(regexp = "RENT|SALE", message = "RENT သို့မဟုတ် SALE သာ ရွေးနိုင်ပါတယ်")
    private String listingType = "RENT";

    @NotBlank(message = "ခေါင်းစဉ် ထည့်ပါ")
    @Size(max = 255, message = "ခေါင်းစဉ် ရှည်လွန်းပါတယ်")
    private String title;

    @NotBlank(message = "Property အမျိုးအစား ရွေးပါ")
    @Size(max = 50)
    private String propertyType = "Apartment";

    // RENT ဆိုရင် တစ်လငှားခ၊ SALE ဆိုရင် ရောင်းဈေး (MMK)
    @NotNull(message = "ဈေးနှုန်း ထည့်ပါ")
    @Positive(message = "ဈေးနှုန်းက 0 ထက် ကြီးရပါမယ်")
    @Digits(integer = 12, fraction = 2, message = "ဈေးနှုန်း ကြီးလွန်းပါတယ်")
    private BigDecimal price;

    // ---- RENT အတွက်ပဲ သုံးမယ့် field ၃ ခု ----
    @Min(value = 1, message = "Deposit ကို 1 လမှ 3 လအတွင်း ရွေးပါ")
    @Max(value = 3, message = "Deposit ကို 1 လမှ 3 လအတွင်း ရွေးပါ")
    private Integer depositMonths = 2;

    @Min(value = 1, message = "အနည်းဆုံး 1 လ ဖြစ်ရပါမယ်")
    private Integer minimumLease = 12;      // လ

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableFrom;

    // ---- Location and details ----
    @NotBlank(message = "လိပ်စာ ထည့်ပါ")
    @Size(max = 255, message = "လိပ်စာ ရှည်လွန်းပါတယ်")
    private String address;

    @NotBlank(message = "တိုင်း/ပြည်နယ် ထည့်ပါ")
    @Size(max = 100, message = "စာလုံး 100 ထက် မကျော်ရပါ")
    private String region;

    @NotBlank(message = "မြို့ ထည့်ပါ")
    @Size(max = 100, message = "စာလုံး 100 ထက် မကျော်ရပါ")
    private String city;

    @NotBlank(message = "မြို့နယ် ထည့်ပါ")
    @Size(max = 100, message = "စာလုံး 100 ထက် မကျော်ရပါ")
    private String township;

    @Min(value = 0, message = "အနုတ် မဖြစ်ရပါ")
    private Integer bedrooms;

    @Min(value = 0, message = "အနုတ် မဖြစ်ရပါ")
    private Integer bathrooms;

    @PositiveOrZero(message = "အနုတ် မဖြစ်ရပါ")
    @Digits(integer = 10, fraction = 2, message = "ဧရိယာ ကြီးလွန်းပါတယ်")
    private BigDecimal areaSqft;

    private String description;

    // ပထမဆုံးပုံက cover ဖြစ်မယ်
    private List<MultipartFile> photos = new ArrayList<>();
}
