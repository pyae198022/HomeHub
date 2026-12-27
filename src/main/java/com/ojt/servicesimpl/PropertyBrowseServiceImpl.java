package com.ojt.servicesimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ojt.dto.BuyerPropertyCard;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyAvailabilityStatus;
import com.ojt.enums.UserStatus;
import com.ojt.model.Property;
import com.ojt.repo.PropertyRepository;
import com.ojt.services.PropertyBrowseService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PropertyBrowseServiceImpl implements PropertyBrowseService {

    private static final BigDecimal ONE_LAKH = new BigDecimal("100000");

    private final PropertyRepository propertyRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BuyerPropertyCard> getApprovedProperties() {
        List<Property> approved = propertyRepository
                .findByApprovalStatusOrderByCreatedAtDesc(PropertyApprovalStatus.APPROVED);

        List<BuyerPropertyCard> cards = new ArrayList<>();
        for (int i = 0; i < approved.size(); i++) {
            Property p = approved.get(i);
            // Hide listings belonging to suspended/deactivated sellers or unavailable properties.
            if (p.getSeller() != null && p.getSeller().getStatus() != UserStatus.ACTIVE) {
                continue;
            }
            if (p.getAvailabilityStatus() != null && p.getAvailabilityStatus() != PropertyAvailabilityStatus.AVAILABLE) {
                continue;
            }

            boolean isRent = p.getListingType() != null
                    && p.getListingType().toLowerCase(Locale.ROOT).contains("rent");
            String listingKey = isRent ? "rent" : "sale";
            String badgeLabel = isRent ? "For rent" : "For sale";
            String region = firstNonBlank(p.getRegion(), p.getCity(), "Myanmar");
            String township = firstNonBlank(p.getTownship(), p.getCity(), region);
            String propType = firstNonBlank(p.getPropertyType(), "House");
            String typeKey = propType.toLowerCase(Locale.ROOT);

            BigDecimal price = p.getPrice() != null ? p.getPrice() : BigDecimal.ZERO;
            long priceLakhs = price.divide(ONE_LAKH, 0, RoundingMode.HALF_UP).longValue();
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
            nf.setMaximumFractionDigits(0);
            String priceDisplay = "MMK " + nf.format(price) + (isRent ? " / mo" : "");
            String lakhsDisplay = nf.format(priceLakhs) + " lakhs" + (isRent ? " / month" : "");

            int bedrooms = p.getBedrooms() != null ? p.getBedrooms() : 0;
            int bathrooms = p.getBathrooms() != null ? p.getBathrooms() : 0;
            String locationLine = township.equalsIgnoreCase(region) ? region : township + ", " + region;
            String metaLine;
            if ("land".equals(typeKey)) {
                String areaLabel = (p.getAreaSqft() != null)
                        ? nf.format(p.getAreaSqft()) + " sq ft"
                        : "Land plot";
                metaLine = areaLabel + " · " + locationLine;
            } else {
                metaLine = bedrooms + " bed · " + bathrooms + " bath · " + locationLine;
            }

            long dateOrder = p.getCreatedAt() != null
                    ? p.getCreatedAt().toEpochSecond(ZoneOffset.UTC)
                    : approved.size() - i;

            String coverTheme = pickCoverTheme(typeKey, i);

            cards.add(new BuyerPropertyCard(
                    p.getPropertyId(),
                    p.getTitle(),
                    listingKey,
                    badgeLabel,
                    region,
                    township,
                    typeKey,
                    priceLakhs,
                    priceDisplay,
                    lakhsDisplay,
                    bedrooms,
                    metaLine,
                    dateOrder,
                    coverTheme));
        }
        return cards;
    }

    private String pickCoverTheme(String typeKey, int index) {
        if ("land".equals(typeKey)) return "land";
        if ("condo".equals(typeKey)) return "modern-gold";
        if ("apartment".equals(typeKey)) return "modern-blue";
        return switch (index % 3) {
            case 0 -> "cottage";
            case 1 -> "modern-blue";
            default -> "modern-gold";
        };
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }
}
