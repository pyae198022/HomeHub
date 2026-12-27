package com.ojt.dto;

import java.time.LocalDate;
import java.util.List;

public record AdminPropertyDetail(
        Long propertyId,
        String title,
        String propertyType,
        String listingType,
        String priceLabel,
        String depositLabel,
        Integer minimumLease,
        LocalDate availableFrom,
        String address,
        String city,
        String township,
        String region,
        Integer bedrooms,
        Integer bathrooms,
        String areaSqft,
        String description,
        String approvalStatus,
        String availabilityStatus,
        String createdLabel,
        String updatedLabel,
        Long sellerId,
        String sellerName,
        String sellerEmail,
        String sellerPhone,
        String sellerStatus,
        List<String> imageUrls,
        List<String> features,
        List<AdminReviewItem> reviews,
        String latestReviewLabel) {
}
