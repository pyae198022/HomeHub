package com.ojt.services;

import com.ojt.dto.PropertyForm;
import com.ojt.model.Property;
import com.ojt.model.User;
import java.util.List;

public interface PropertyService {
    Property createProperty(PropertyForm form, User seller);

        List<Property> getMyProperties(User seller, String type, String keyword);

        long countMyProperties(User seller, String type);

        PropertyForm getEditForm(Long propertyId, User seller);

        void updateProperty(Long propertyId, PropertyForm form, User seller);

        Property getMyProperty(Long propertyId, User seller);

        void deleteProperty(Long propertyId, User seller);
}
