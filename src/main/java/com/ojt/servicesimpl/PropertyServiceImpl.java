package com.ojt.servicesimpl;

import com.ojt.dto.PropertyForm;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyAvailabilityStatus;
import com.ojt.model.Property;
import com.ojt.model.User;
import com.ojt.repo.PropertyRepository;
import com.ojt.services.PropertyService;
import org.springframework.stereotype.Service;


@Service
public class PropertyServiceImpl implements PropertyService {
    private final PropertyRepository propertyRepository;

    // Constructor Injection: Spring က PropertyRepository ကို အလိုအလျောက် ထည့်ပေးတယ်
    public PropertyServiceImpl(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Override
    public Property createProperty(PropertyForm form, User seller) {

        // 1. Form ထဲက data ကို Entity ထဲ ကူးထည့်
        Property property = new Property();
        property.setListingType(form.getListingType());
        property.setTitle(form.getTitle());
        property.setPropertyType(form.getPropertyType());
        property.setPrice(form.getPrice());
        property.setAddress(form.getAddress());
        property.setCity(form.getCity());
        property.setTownship(form.getTownship());
        property.setBedrooms(form.getBedrooms());
        property.setBathrooms(form.getBathrooms());
        property.setDescription(form.getDescription());

        // 2. စည်းမျဉ်းများ (business rules)
        property.setSeller(seller);                                          // ဘယ်သူ တင်တာလဲ
        property.setApprovalStatus(PropertyApprovalStatus.PENDING);          // Admin approve မလုပ်မချင်း မပြ
        property.setAvailabilityStatus(PropertyAvailabilityStatus.AVAILABLE);

        // 3. Database ထဲ သိမ်း (INSERT INTO properties ...)
        return propertyRepository.save(property);
    }
    
}
