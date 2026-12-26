package com.ojt.services;

import com.ojt.dto.PropertyForm;
import com.ojt.model.Property;
import com.ojt.model.User;

public interface PropertyService {
    Property createProperty(PropertyForm form, User seller);
}
