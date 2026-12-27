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
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;

@Service
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final ImageStorageService imageStorageService;

    public PropertyServiceImpl(PropertyRepository propertyRepository,
                               ImageStorageService imageStorageService) {
        this.propertyRepository = propertyRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    public Property createProperty(PropertyForm form, User seller) {
        Property property = new Property();

        // 1. Copy the form data
        copyBasicFields(form, property);

        // 2. Deposit, lease and date are only for RENT
        if (form.getListingType().equals("RENT")) {
            copyRentFields(form, property);
        }

        // 3. Set the owner and the first status
        property.setSeller(seller);
        property.setApprovalStatus(PropertyApprovalStatus.PENDING);
        property.setAvailabilityStatus(PropertyAvailabilityStatus.AVAILABLE);

        // 4. Add the photos
        addPhotos(form, property);

        // 5. Save the property and its photos to the database
        return propertyRepository.save(property);
    }


        // ---- My listings ----

    @Override
    public List<Property> getMyProperties(User seller, String type, String keyword) {

        // 1. Get all properties of this seller from the database
        List<Property> allProperties = propertyRepository.findBySellerOrderByCreatedAtDesc(seller);

        // 2. Keep only the properties that match the tab and the search box
        List<Property> result = new ArrayList<>();
        for (Property property : allProperties) {
            boolean typeMatches = type.equals("ALL") || type.equals(property.getListingType());
            boolean keywordMatches = keyword.isBlank()
                    || containsText(property.getTitle(), keyword)
                    || containsText(property.getCity(), keyword)
                    || containsText(property.getTownship(), keyword);

            if (typeMatches && keywordMatches) {
                result.add(property);
            }
        }
        return result;
    }

    @Override
    public long countMyProperties(User seller, String type) {
        if (type.equals("ALL")) {
            return propertyRepository.countBySeller(seller);
        }
        return propertyRepository.countBySellerAndListingType(seller, type);
    }

    // true if "text" contains "keyword" (not case sensitive)
    private boolean containsText(String text, String keyword) {
        return text != null && text.toLowerCase().contains(keyword.toLowerCase());
    }

    private void copyBasicFields(PropertyForm form, Property property) {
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
    }

    private void copyRentFields(PropertyForm form, Property property) {
        // deposit = monthly rent x number of months
        BigDecimal months = BigDecimal.valueOf(form.getDepositMonths());
        property.setDeposit(form.getPrice().multiply(months));

        property.setMinimumLease(form.getMinimumLease());
        property.setAvailableFrom(form.getAvailableFrom());
    }

    private void addPhotos(PropertyForm form, Property property) {
        boolean isCover = true;    // the first photo is the cover

        for (MultipartFile photo : form.getPhotos()) {
            // The browser sends one empty file when no photo is chosen
            if (photo.isEmpty()) {
                continue;
            }

            PropertyImage image = new PropertyImage();
            image.setProperty(property);
            image.setImageUrl(imageStorageService.save(photo));
            image.setIsCover(isCover);
            property.getImages().add(image);

            isCover = false;
        }
    }
}
