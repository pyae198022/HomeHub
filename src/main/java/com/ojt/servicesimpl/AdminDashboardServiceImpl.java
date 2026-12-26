package com.ojt.servicesimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.AdminPropertyItem;
import com.ojt.dto.AdminUserItem;
import com.ojt.dto.PendingPropertyItem;
import com.ojt.dto.ReportedPropertyItem;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyReportStatus;
import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.model.Property;
import com.ojt.model.PropertyReport;
import com.ojt.model.User;
import com.ojt.repo.PropertyReportRepository;
import com.ojt.repo.PropertyRepository;
import com.ojt.repo.UserRepository;
import com.ojt.services.AdminDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final BigDecimal ONE_LAKH = new BigDecimal("100000");

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final PropertyReportRepository propertyReportRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardSummary getDashboardSummary() {
        long liveProperties = propertyRepository.countByApprovalStatus(PropertyApprovalStatus.APPROVED);
        long totalProperties = propertyRepository.count();

        List<Property> pendingList = propertyRepository
                .findByApprovalStatusOrderByCreatedAtAsc(PropertyApprovalStatus.PENDING);

        long totalUsers = userRepository.count();
        long sellerCount = userRepository.countByRole(UserRole.SELLER);
        long buyerCount = userRepository.countByRole(UserRole.BUYER);
        long adminCount = userRepository.countByRole(UserRole.ADMIN);
        long suspendedUsers = userRepository.countByStatus(UserStatus.SUSPENDED);
        long deactivatedUsers = userRepository.countByStatus(UserStatus.DEACTIVATED);

        List<PropertyReport> openReports = propertyReportRepository
                .findByStatusOrderByCreatedAtAsc(PropertyReportStatus.OPEN);

        String oldestReportLabel = "No open reports";
        if (!openReports.isEmpty() && openReports.get(0).getCreatedAt() != null) {
            long days = Math.max(0, Duration.between(openReports.get(0).getCreatedAt(), LocalDateTime.now()).toDays());
            oldestReportLabel = days == 0 ? "oldest: today" : "oldest: " + days + (days == 1 ? " day" : " days");
        }

        List<PendingPropertyItem> pendingItems = new ArrayList<>();
        for (int i = 0; i < pendingList.size(); i++) {
            Property p = pendingList.get(i);
            String location = firstNonBlank(p.getCity(), p.getTownship(), p.getRegion(), "Myanmar");
            String propType = firstNonBlank(p.getPropertyType(), "Property");
            String listingType = formatListingType(p.getListingType());
            String priceText = formatPriceWithLakhs(p.getPrice());
            String metaLine = location + " · " + propType + " · " + listingType + " · " + priceText;

            String sellerName = (p.getSeller() != null && p.getSeller().getFullName() != null)
                    ? p.getSeller().getFullName()
                    : "Seller";
            String submittedLine = "by " + sellerName + " · submitted " + formatRelativeTime(p.getCreatedAt());

            String thumbType = (propType.equalsIgnoreCase("Commercial") || i % 2 == 0)
                    ? "commercial"
                    : "townhouse";

            pendingItems.add(new PendingPropertyItem(
                    p.getPropertyId(),
                    p.getTitle(),
                    metaLine,
                    submittedLine,
                    thumbType));
        }

        // Group open reports by property so each reported property shows its total open count.
        Map<Long, List<PropertyReport>> groupedReports = new LinkedHashMap<>();
        for (PropertyReport report : openReports) {
            Long propId = report.getProperty() != null ? report.getProperty().getPropertyId() : report.getReportId();
            groupedReports.computeIfAbsent(propId, k -> new ArrayList<>()).add(report);
        }

        List<ReportedPropertyItem> reportedItems = new ArrayList<>();
        for (Map.Entry<Long, List<PropertyReport>> entry : groupedReports.entrySet()) {
            List<PropertyReport> list = entry.getValue();
            PropertyReport latest = list.get(list.size() - 1);
            String title = latest.getProperty() != null ? latest.getProperty().getTitle() : "Property listing";
            long count = list.size();
            String countText = count == 1 ? "Reported once" : "Reported " + count + " times";
            String reason = firstNonBlank(latest.getReason(), "Flagged for review");

            reportedItems.add(new ReportedPropertyItem(
                    latest.getReportId(),
                    entry.getKey(),
                    title,
                    count,
                    countText + " · \"" + reason + "\""));
        }

        return new AdminDashboardSummary(
                liveProperties,
                totalProperties,
                pendingList.size(),
                totalUsers,
                sellerCount,
                buyerCount,
                adminCount,
                reportedItems.size(),
                oldestReportLabel,
                suspendedUsers,
                deactivatedUsers,
                pendingItems,
                reportedItems);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminPropertyItem> getAllProperties(PropertyApprovalStatus status) {
        List<Property> properties = (status == null)
                ? propertyRepository.findAllByOrderByCreatedAtDesc()
                : propertyRepository.findByApprovalStatusOrderByCreatedAtDesc(status);

        List<AdminPropertyItem> items = new ArrayList<>();
        for (int i = 0; i < properties.size(); i++) {
            Property p = properties.get(i);
            String location = firstNonBlank(p.getCity(), p.getTownship(), p.getRegion(), "Myanmar");
            String propType = firstNonBlank(p.getPropertyType(), "Property");
            String listingType = formatListingType(p.getListingType());
            String priceText = formatPriceWithLakhs(p.getPrice());
            String metaLine = location + " · " + propType + " · " + listingType + " · " + priceText;

            String sellerName = (p.getSeller() != null && p.getSeller().getFullName() != null)
                    ? p.getSeller().getFullName()
                    : "Seller";
            String sellerLine = "by " + sellerName + " · listed " + formatRelativeTime(p.getCreatedAt());

            PropertyApprovalStatus approval = p.getApprovalStatus() == null
                    ? PropertyApprovalStatus.PENDING
                    : p.getApprovalStatus();
            String thumbType = (propType.equalsIgnoreCase("Commercial") || i % 2 == 0)
                    ? "commercial"
                    : "townhouse";

            items.add(new AdminPropertyItem(
                    p.getPropertyId(),
                    p.getTitle(),
                    metaLine,
                    sellerLine,
                    approval.name(),
                    p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate().toString() : "",
                    thumbType));
        }
        return items;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserItem> getAllUsers(UserRole role) {
        List<User> users = (role == null)
                ? userRepository.findAllByOrderByCreatedAtDesc()
                : userRepository.findByRoleOrderByCreatedAtDesc(role);

        List<AdminUserItem> items = new ArrayList<>();
        for (User user : users) {
            String displayName = firstNonBlank(user.getFullName(), user.getEmail(), "User");
            items.add(new AdminUserItem(
                    user.getUserId(),
                    displayName,
                    user.getEmail(),
                    firstNonBlank(user.getPhone(), "—"),
                    user.getRole() == null ? "USER" : user.getRole().name(),
                    user.getStatus() == null ? "ACTIVE" : user.getStatus().name(),
                    user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().toString() : "",
                    extractInitials(displayName)));
        }
        return items;
    }

    private String extractInitials(String nameOrEmail) {
        String clean = nameOrEmail.trim();
        int atIdx = clean.indexOf('@');
        String base = atIdx > 0 ? clean.substring(0, atIdx) : clean;
        String[] parts = base.split("[\\s._-]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return base.substring(0, Math.min(2, base.length())).toUpperCase();
    }

    @Override
    @Transactional
    public void approveProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        property.setApprovalStatus(PropertyApprovalStatus.APPROVED);
        propertyRepository.save(property);
    }

    @Override
    @Transactional
    public void rejectProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        property.setApprovalStatus(PropertyApprovalStatus.REJECTED);
        propertyRepository.save(property);
    }

    private String formatPriceWithLakhs(BigDecimal price) {
        if (price == null) {
            return "Price on request";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        BigDecimal lakhs = price.divide(ONE_LAKH, 0, RoundingMode.HALF_UP);
        return "MMK " + nf.format(price) + " (" + nf.format(lakhs) + " lakhs)";
    }

    private String formatListingType(String listingType) {
        if (listingType == null || listingType.isBlank()) {
            return "For sale";
        }
        if (listingType.toLowerCase(Locale.ROOT).contains("rent")) {
            return "For rent";
        }
        return "For sale";
    }

    private String formatRelativeTime(LocalDateTime createdAt) {
        if (createdAt == null) {
            return "recently";
        }
        long days = Duration.between(createdAt, LocalDateTime.now()).toDays();
        if (days <= 0) {
            return "today";
        }
        if (days == 1) {
            return "1 day ago";
        }
        return days + " days ago";
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
