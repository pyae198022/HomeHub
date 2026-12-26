package com.ojt.services;

import com.ojt.dto.PropertyForm;
import com.ojt.model.Property;
import com.ojt.model.User;
import java.util.List;

public interface PropertyService {
    Property createProperty(PropertyForm form, User seller);

        List<Property> getMyProperties(User seller, String type, String keyword);

        long countMyProperties(User seller, String type);
}
