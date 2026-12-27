package com.ojt.dto;

public record BuyerPropertyCard(
        Long propertyId,
        String title,
        String listingKey,
        String badgeLabel,
        String region,
        String township,
        String typeKey,
        long priceLakhs,
        String priceDisplay,
        String lakhsDisplay,
        int bedrooms,
        String metaLine,
        long dateOrder,
        String coverTheme) {
}
