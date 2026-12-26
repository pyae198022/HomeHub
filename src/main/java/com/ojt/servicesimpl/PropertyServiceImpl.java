package com.ojt.servicesimpl;

import com.ojt.dto.PropertyForm;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyAvailabilityStatus;
import com.ojt.model.Property;
import com.ojt.model.PropertyImage;
import com.ojt.model.User;
import com.ojt.repo.PropertyRepository;
import com.ojt.services.ImageStorageService;
import com.ojt.services.PropertyService;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final ImageStorageService imageStorageService;

    // Constructor Injection: Spring က အလိုအလျောက် ထည့်ပေးတယ်
    public PropertyServiceImpl(PropertyRepository propertyRepository,
                               ImageStorageService imageStorageService) {
        this.propertyRepository = propertyRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    @Transactional      // Property နဲ့ ပုံတွေ အကုန် save ဖြစ်၊ ဒါမှမဟုတ် ဘာမှ မဖြစ်
    public Property createProperty(PropertyForm form, User seller) {

        // 1. Form ထဲက data ကို Entity ထဲ ကူးထည့်
        Property property = new Property();
        property.setListingType(form.getListingType());
        property.setTitle(form.getTitle());
        property.setPropertyType(form.getPropertyType());
        property.setPrice(form.getPrice());
        property.setAddress(form.getAddress());
        property.setRegion(form.getRegion());
        property.setCity(form.getCity());
        property.setTownship(form.getTownship());
        property.setBedrooms(form.getBedrooms());
        property.setBathrooms(form.getBathrooms());
        property.setAreaSqft(form.getAreaSqft());
        property.setDescription(form.getDescription());

        // 2. RENT ဆိုမှ သိမ်း၊ SALE ဆိုရင် null
        if ("RENT".equals(form.getListingType())) {
            if (form.getDepositMonths() != null) {
                // ဥပမာ 2,400,000 x 2 လ = 4,800,000
                property.setDeposit(form.getPrice().multiply(BigDecimal.valueOf(form.getDepositMonths())));
            }
            property.setMinimumLease(form.getMinimumLease());
            property.setAvailableFrom(form.getAvailableFrom());
        }

        // 3. စည်းမျဉ်းများ (business rules)
        property.setSeller(seller);
        property.setApprovalStatus(PropertyApprovalStatus.PENDING);     // Admin approve မလုပ်မချင်း မပြ
        property.setAvailabilityStatus(PropertyAvailabilityStatus.AVAILABLE);

        // 4. ပုံတွေ ထည့် (ပထမဆုံးပုံက cover)
        for (MultipartFile photo : form.getPhotos()) {
            PropertyImage image = new PropertyImage();
            image.setProperty(property);
            image.setImageUrl(imageStorageService.save(photo));
            image.setIsCover(property.getImages().isEmpty());
            property.getImages().add(image);
        }

        // 5. Database ထဲ သိမ်း (ပုံတွေကိုပါ cascade နဲ့ တစ်ခါတည်း သိမ်းတယ်)
        return propertyRepository.save(property);
    }
}
