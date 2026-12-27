package com.ojt.dto;

public record AdminPropertyRow(
        Long propertyId,
        String title,
        String subtitle,
        String listingLabel,
        boolean rent,
        String sellerName,
        String priceDisplay,
        String lakhsDisplay,
        String statusLabel,
        String statusKey,
        boolean pending,
        String thumbType) {
}
