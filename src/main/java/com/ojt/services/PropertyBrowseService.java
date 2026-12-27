package com.ojt.services;

import com.ojt.dto.BuyerPropertyCard;
import java.util.List;

public interface PropertyBrowseService {

    List<BuyerPropertyCard> getApprovedProperties();
}
