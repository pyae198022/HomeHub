package com.ojt.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class PropertyForm { 
    
    @NotBlank(message = "RENT သို့မဟုတ် SALE ရွေးပါ")
    @Pattern(regexp = "RENT|SALE", message = "RENT သို့မဟုတ် SALE သာ ရွေးနိုင်ပါတယ်")
    private String listingType;

    @NotBlank(message = "ခေါင်းစဉ် ထည့်ပါ")
    private String title;

    private String propertyType;    // Apartment, House, Condo, Land

    @NotNull(message = "ဈေးနှုန်း ထည့်ပါ")
    @Positive(message = "ဈေးနှုန်းက 0 ထက် ကြီးရပါမယ်")
    private BigDecimal price;       // MMK

    @NotBlank(message = "လိပ်စာ ထည့်ပါ")
    private String address;

    @NotBlank(message = "မြို့ ထည့်ပါ")
    private String city;

    @NotBlank(message = "မြို့နယ် ထည့်ပါ")
    private String township;

    @Min(value = 0, message = "အိပ်ခန်းအရေအတွက် အနုတ် မဖြစ်ရပါ")
    private Integer bedrooms;

    @Min(value = 0, message = "ရေချိုးခန်းအရေအတွက် အနုတ် မဖြစ်ရပါ")
    private Integer bathrooms;

    private String description;
}
