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
import com.ojt.repo.PropertyImageRepository;
import java.math.RoundingMode;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;

@Service
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final ImageStorageService imageStorageService;
    private final PropertyImageRepository propertyImageRepository;

    public PropertyServiceImpl(PropertyRepository propertyRepository,
            ImageStorageService imageStorageService,
            PropertyImageRepository propertyImageRepository) {
        this.propertyRepository = propertyRepository;
        this.imageStorageService = imageStorageService;
        this.propertyImageRepository = propertyImageRepository;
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

    // ---- Edit and delete ----

    @Override
    public PropertyForm getEditForm(Long propertyId, User seller) {
        Property property = findMyProperty(propertyId, seller);

        // Copy the saved data into a form, so the page can show it
        PropertyForm form = new PropertyForm();
        form.setListingType(property.getListingType());
        form.setTitle(property.getTitle());
        form.setPropertyType(property.getPropertyType());
        form.setPrice(property.getPrice());
        form.setAddress(property.getAddress());
        form.setRegion(property.getRegion());
        form.setCity(property.getCity());
        form.setTownship(property.getTownship());
        form.setBedrooms(property.getBedrooms());
        form.setBathrooms(property.getBathrooms());
        form.setAreaSqft(property.getAreaSqft());
        form.setDescription(property.getDescription());

        if (property.getListingType().equals("RENT")) {
            form.setMinimumLease(property.getMinimumLease());
            form.setAvailableFrom(property.getAvailableFrom());

            // The deposit is saved as money, the form wants months
            // e.g. 4,800,000 / 2,400,000 = 2 months
            if (property.getDeposit() != null) {
                BigDecimal months = property.getDeposit().divide(property.getPrice(), RoundingMode.HALF_UP);
                form.setDepositMonths(months.intValue());
            }
        }
        return form;
    }

    @Override
    public void updateProperty(Long propertyId, PropertyForm form, User seller) {
        Property property = findMyProperty(propertyId, seller);

        // 1. Copy the new form data
        copyBasicFields(form, property);

        // 2. RENT keeps the rent fields, SALE clears them
        if (form.getListingType().equals("RENT")) {
            copyRentFields(form, property);
        } else {
            property.setDeposit(null);
            property.setMinimumLease(null);
            property.setAvailableFrom(null);
        }

        // 3. The admin must check the changes again
        property.setApprovalStatus(PropertyApprovalStatus.PENDING);

        // 4. Save: UPDATE properties SET ... WHERE property_id = ?
        propertyRepository.save(property);
        
    }

    @Override
    public Property getMyProperty(Long propertyId, User seller) {
        return findMyProperty(propertyId, seller);
    }

    @Override
    @Transactional
    public void deleteProperty(Long propertyId, User seller) {
        Property property = findMyProperty(propertyId, seller);

        // 1. Delete the photos first (they point to this property)
        propertyImageRepository.deleteAll(property.getImages());

        // 2. Delete the property: DELETE FROM properties WHERE property_id = ?
        propertyRepository.delete(property);

        // 3. Run the SQL now, so a database error happens inside this method
        propertyRepository.flush();
    }

    // Find a property, but only if it belongs to this seller.
    // Otherwise show "404 Not Found".
    private Property findMyProperty(Long propertyId, User seller) {
        Optional<Property> result = propertyRepository.findByPropertyIdAndSeller(propertyId, seller);

        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found");
        }
        return result.get();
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
        boolean isCover = true; // the first photo is the cover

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
