package com.ojt.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class PropertyForm {

    @NotNull(message = "Choose RENT or SALE")
    @Pattern(regexp = "RENT|SALE", message = "Listing type must be RENT or SALE")
    private String listingType = "RENT";

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be 255 characters or less")
    private String title;

    @NotBlank(message = "Property type is required")
    @Size(max = 50)
    private String propertyType = "Apartment";

    // Monthly rent for RENT, sale price for SALE (MMK)
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    @Digits(integer = 12, fraction = 2, message = "Price is too large")
    private BigDecimal price;

    // ---- RENT only ----
    @NotNull(message = "Choose the deposit")
    @Min(value = 1, message = "Deposit must be 1 to 3 months")
    @Max(value = 3, message = "Deposit must be 1 to 3 months")
    private Integer depositMonths = 2;

    @Min(value = 1, message = "Minimum lease must be at least 1 month")
    private Integer minimumLease = 12;      // months

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableFrom;

    // ---- Location and details ----
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must be 255 characters or less")
    private String address;

    @NotBlank(message = "State / Region is required")
    @Size(max = 100, message = "Must be 100 characters or less")
    private String region;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "Must be 100 characters or less")
    private String city;

    @NotBlank(message = "Township is required")
    @Size(max = 100, message = "Must be 100 characters or less")
    private String township;

    @Min(value = 0, message = "Must be 0 or more")
    private Integer bedrooms;

    @Min(value = 0, message = "Must be 0 or more")
    private Integer bathrooms;

    @PositiveOrZero(message = "Must be 0 or more")
    @Digits(integer = 10, fraction = 2, message = "Area is too large")
    private BigDecimal areaSqft;

    private String description;

    @Size(max = 10, message = "You can upload up to 10 photos")
    private List<MultipartFile> photos = new ArrayList<>();

    @AssertTrue(message = "Only JPG or PNG photos are allowed")
    public boolean isPhotoTypeValid() {
        for (MultipartFile photo : photos) {
            String type = photo.getContentType();
            if (!photo.isEmpty() && !"image/jpeg".equals(type) && !"image/png".equals(type)) {
                return false;
            }
        }
        return true;
    }
}
