package com.ojt.servicesimpl;

import com.ojt.dto.PropertyForm;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyAvailabilityStatus;
import com.ojt.model.Property;
import com.ojt.model.User;
import com.ojt.repo.PropertyRepository;
import com.ojt.services.PropertyService;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;

    public PropertyServiceImpl(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Override
    public Property createProperty(PropertyForm form, User seller) {

        // Copy form data to the entity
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

        // RENT only fields stay null for SALE
        if ("RENT".equals(form.getListingType())) {
            if (form.getDepositMonths() != null) {
                // e.g. 2,400,000 x 2 months = 4,800,000
                property.setDeposit(form.getPrice().multiply(BigDecimal.valueOf(form.getDepositMonths())));
            }
            property.setMinimumLease(form.getMinimumLease());
            property.setAvailableFrom(form.getAvailableFrom());
        }

        // New listings wait for admin approval
        property.setSeller(seller);
        property.setApprovalStatus(PropertyApprovalStatus.PENDING);
        property.setAvailabilityStatus(PropertyAvailabilityStatus.AVAILABLE);

        return propertyRepository.save(property);
    }
}
