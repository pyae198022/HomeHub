package com.ojt.servicesimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ojt.dto.AdminDashboardSummary;
import com.ojt.dto.AdminPropertyDetail;
import com.ojt.dto.AdminPropertyItem;
import com.ojt.dto.AdminPropertiesView;
import com.ojt.dto.AdminPropertyRow;
import com.ojt.dto.AdminReportRow;
import com.ojt.dto.AdminReportsView;
import com.ojt.dto.AdminReviewItem;
import com.ojt.dto.AdminStatusHistoryItem;
import com.ojt.dto.AdminUserDetail;
import com.ojt.dto.AdminUserRow;
import com.ojt.dto.AdminUsersView;
import com.ojt.dto.PendingPropertyItem;
import com.ojt.dto.ReportedPropertyItem;
import com.ojt.enums.PropertyApprovalStatus;
import com.ojt.enums.PropertyAvailabilityStatus;
import com.ojt.enums.PropertyReportStatus;
import com.ojt.enums.PropertyReviewDecision;
import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.model.Property;
import com.ojt.model.PropertyImage;
import com.ojt.model.PropertyReport;
import com.ojt.model.PropertyReview;
import com.ojt.model.User;
import com.ojt.model.UserStatusHistory;
import com.ojt.repo.InquiryRepository;
import com.ojt.repo.PropertyReportRepository;
import com.ojt.repo.PropertyRepository;
import com.ojt.repo.PropertyReviewRepository;
import com.ojt.repo.RentalApplicationRepository;
import com.ojt.repo.UserRepository;
import com.ojt.repo.UserStatusHistoryRepository;
import com.ojt.services.AdminDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final BigDecimal ONE_LAKH = new BigDecimal("100000");

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final PropertyReportRepository propertyReportRepository;
    private final InquiryRepository inquiryRepository;
    private final RentalApplicationRepository rentalApplicationRepository;
    private final UserStatusHistoryRepository userStatusHistoryRepository;
    private final PropertyReviewRepository propertyReviewRepository;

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

        List<AdminPropertyItem> pendingItems = new ArrayList<>();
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

            pendingItems.add(new AdminPropertyItem(
                    p.getPropertyId(),
                    p.getTitle(),
                    metaLine,
                    submittedLine,
                    p.getApprovalStatus() != null ? p.getApprovalStatus().name() : "PENDING",
                    p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate().toString() : "",
                    (propType.equalsIgnoreCase("Commercial") || i % 2 == 0) ? "commercial" : "townhouse"));
        }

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
    public AdminPropertiesView getPropertiesView(String statusFilter, String query) {
        String normalizedFilter = (statusFilter == null || statusFilter.isBlank())
                ? "all"
                : statusFilter.trim().toLowerCase(Locale.ROOT);
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        List<Property> allProps = new ArrayList<>(propertyRepository.findAllByOrderByCreatedAtDesc());
        // Always show PENDING properties first, then APPROVED, then REJECTED.
        allProps.sort(Comparator.comparingInt(p -> statusSortOrder(p.getApprovalStatus())));

        long pendingCount = allProps.stream()
                .filter(p -> p.getApprovalStatus() == PropertyApprovalStatus.PENDING).count();
        long approvedCount = allProps.stream()
                .filter(p -> p.getApprovalStatus() == PropertyApprovalStatus.APPROVED).count();
        long rejectedCount = allProps.stream()
                .filter(p -> p.getApprovalStatus() == PropertyApprovalStatus.REJECTED).count();
        long openReportCount = countDistinctReportedProperties();

        List<AdminPropertyRow> rows = new ArrayList<>();
        for (int i = 0; i < allProps.size(); i++) {
            Property p = allProps.get(i);
            PropertyApprovalStatus st = p.getApprovalStatus() != null
                    ? p.getApprovalStatus()
                    : PropertyApprovalStatus.PENDING;

            if ("pending".equals(normalizedFilter) && st != PropertyApprovalStatus.PENDING) continue;
            if ("approved".equals(normalizedFilter) && st != PropertyApprovalStatus.APPROVED) continue;
            if ("rejected".equals(normalizedFilter) && st != PropertyApprovalStatus.REJECTED) continue;

            String sellerName = (p.getSeller() != null && p.getSeller().getFullName() != null)
                    ? p.getSeller().getFullName().trim()
                    : "Seller";
            String city = firstNonBlank(p.getCity(), p.getTownship(), p.getRegion(), "Myanmar");
            String propType = firstNonBlank(p.getPropertyType(), "Property");

            if (!normalizedQuery.isEmpty()) {
                String haystack = (firstNonBlank(p.getTitle()) + " " + city + " " + propType + " " + sellerName)
                        .toLowerCase(Locale.ROOT);
                if (!haystack.contains(normalizedQuery)) continue;
            }

            boolean isRent = p.getListingType() != null
                    && p.getListingType().toLowerCase(Locale.ROOT).contains("rent");
            String listingLabel = isRent ? "For rent" : "For sale";
            String priceDisplay = formatPriceMain(p.getPrice(), isRent);
            String lakhsDisplay = formatLakhsSub(p.getPrice(), isRent);

            String statusLabel = switch (st) {
                case PENDING -> "Pending";
                case APPROVED -> "Approved";
                case REJECTED -> "Rejected";
            };
            String statusKey = st.name().toLowerCase(Locale.ROOT);

            rows.add(new AdminPropertyRow(
                    p.getPropertyId(),
                    p.getTitle(),
                    city + " · " + propType,
                    listingLabel,
                    isRent,
                    sellerName,
                    priceDisplay,
                    lakhsDisplay,
                    statusLabel,
                    statusKey,
                    st == PropertyApprovalStatus.PENDING,
                    pickThumbType(propType, i)));
        }

        return new AdminPropertiesView(
                allProps.size(),
                pendingCount,
                approvedCount,
                rejectedCount,
                openReportCount,
                normalizedFilter,
                query == null ? "" : query.trim(),
                rows);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUsersView getUsersView(String filter, String query, Long currentAdminId) {
        String normalizedFilter = (filter == null || filter.isBlank())
                ? "all"
                : filter.trim().toLowerCase(Locale.ROOT);
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        List<User> allUsers = userRepository.findAllByOrderByCreatedAtAsc();
        long sellerCount = allUsers.stream().filter(u -> u.getRole() != null && u.getRole() == UserRole.SELLER).count();
        long buyerCount = allUsers.stream().filter(u -> u.getRole() != null && u.getRole() == UserRole.BUYER).count();
        long suspendedCount = allUsers.stream().filter(u -> u.getStatus() == UserStatus.SUSPENDED).count();
        long pendingCount = propertyRepository.countByApprovalStatus(PropertyApprovalStatus.PENDING);
        long openReportCount = countDistinctReportedProperties();

        List<AdminUserRow> rows = new ArrayList<>();
        for (User u : allUsers) {
            if ("sellers".equals(normalizedFilter) && u.getRole() != UserRole.SELLER) continue;
            if ("buyers".equals(normalizedFilter) && u.getRole() != UserRole.BUYER) continue;
            if ("suspended".equals(normalizedFilter) && u.getStatus() != UserStatus.SUSPENDED) continue;

            String fullName = firstNonBlank(u.getFullName(), u.getEmail(), "User");
            String email = firstNonBlank(u.getEmail());

            if (!normalizedQuery.isEmpty()) {
                String haystack = (fullName + " " + email).toLowerCase(Locale.ROOT);
                if (!haystack.contains(normalizedQuery)) continue;
            }

            boolean isSelf = currentAdminId != null && currentAdminId.equals(u.getUserId());
            String roleLabel = formatRoleLabel(u.getRole());
            String roleKey = u.getRole() != null ? u.getRole().name().toLowerCase(Locale.ROOT) : "buyer";
            UserStatus st = u.getStatus() != null ? u.getStatus() : UserStatus.ACTIVE;
            String statusLabel = formatStatusLabel(st);
            String statusKey = st.name().toLowerCase(Locale.ROOT);

            rows.add(new AdminUserRow(
                    u.getUserId(),
                    extractInitials(fullName),
                    fullName,
                    email,
                    isSelf,
                    roleLabel,
                    roleKey,
                    statusLabel,
                    statusKey,
                    buildActivityText(u),
                    st == UserStatus.ACTIVE,
                    st == UserStatus.SUSPENDED,
                    st == UserStatus.DEACTIVATED));
        }

        return new AdminUsersView(
                allUsers.size(),
                sellerCount,
                buyerCount,
                suspendedCount,
                pendingCount,
                openReportCount,
                normalizedFilter,
                query == null ? "" : query.trim(),
                rows);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDetail getUserDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));

        String fullName = firstNonBlank(user.getFullName(), user.getEmail(), "User");
        DateTimeFormatter monthYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
        DateTimeFormatter dateTimeFmt = DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.ENGLISH);

        String joinedLabel = user.getCreatedAt() != null
                ? "Member since " + user.getCreatedAt().format(monthYear)
                : "—";
        String updatedLabel = user.getUpdatedAt() != null
                ? user.getUpdatedAt().format(dateFmt)
                : "—";

        List<Property> sellerProps = propertyRepository.findBySellerOrderByCreatedAtDesc(user);
        List<AdminPropertyItem> propertyItems = new ArrayList<>();
        for (int i = 0; i < sellerProps.size(); i++) {
            Property p = sellerProps.get(i);
            String location = firstNonBlank(p.getCity(), p.getTownship(), p.getRegion(), "Myanmar");
            String propType = firstNonBlank(p.getPropertyType(), "Property");
            String listingType = formatListingType(p.getListingType());
            String priceText = formatPriceWithLakhs(p.getPrice());
            String metaLine = location + " · " + propType + " · " + listingType + " · " + priceText;
            String submittedLine = "Submitted " + formatRelativeTime(p.getCreatedAt());

            propertyItems.add(new AdminPropertyItem(
                    p.getPropertyId(),
                    p.getTitle(),
                    metaLine,
                    submittedLine,
                    p.getApprovalStatus() != null ? p.getApprovalStatus().name() : "PENDING",
                    p.getCreatedAt() != null ? p.getCreatedAt().format(dateFmt) : "",
                    pickThumbType(propType, i)));
        }

        List<UserStatusHistory> histories = userStatusHistoryRepository.findByUserOrderByCreatedAtDesc(user);
        List<AdminStatusHistoryItem> historyItems = new ArrayList<>();
        for (UserStatusHistory h : histories) {
            String adminName = (h.getAdmin() != null && h.getAdmin().getFullName() != null)
                    ? h.getAdmin().getFullName()
                    : "Admin";
            historyItems.add(new AdminStatusHistoryItem(
                    h.getHistoryId(),
                    h.getPreviousStatus() != null ? h.getPreviousStatus().name() : "—",
                    h.getNewStatus() != null ? h.getNewStatus().name() : "—",
                    firstNonBlank(h.getReason(), "No reason provided"),
                    adminName,
                    h.getCreatedAt() != null ? h.getCreatedAt().format(dateTimeFmt) : "—"));
        }

        return new AdminUserDetail(
                user.getUserId(),
                fullName,
                firstNonBlank(user.getEmail(), "—"),
                firstNonBlank(user.getPhone(), "—"),
                user.getRole() != null ? user.getRole().name() : "BUYER",
                user.getStatus() != null ? user.getStatus().name() : "ACTIVE",
                extractInitials(fullName),
                joinedLabel,
                updatedLabel,
                sellerProps.size(),
                propertyItems,
                historyItems);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminPropertyDetail getPropertyDetail(Long propertyId) {
        Property p = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
        DateTimeFormatter dateTimeFmt = DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.ENGLISH);

        String areaLabel = p.getAreaSqft() != null ? nf.format(p.getAreaSqft()) + " sq ft" : "—";
        String depositLabel = p.getDeposit() != null ? "MMK " + nf.format(p.getDeposit()) : "—";
        String listingType = formatListingType(p.getListingType());
        String priceLabel = formatPriceWithLakhs(p.getPrice());
        if (listingType.equals("For rent") && p.getPrice() != null) {
            priceLabel = priceLabel + " /mo";
        }

        User seller = p.getSeller();
        List<String> imageUrls = p.getImages() == null ? List.of() : p.getImages().stream()
                .map(PropertyImage::getImageUrl)
                .filter(u -> u != null && !u.isBlank())
                .toList();
        List<String> features = p.getFeatureMappings() == null ? List.of() : p.getFeatureMappings().stream()
                .map(m -> m.getFeature() != null ? m.getFeature().getFeatureName() : null)
                .filter(n -> n != null && !n.isBlank())
                .toList();

        List<PropertyReview> reviewEntities = propertyReviewRepository.findByPropertyOrderByReviewedAtDesc(p);
        List<AdminReviewItem> reviewItems = new ArrayList<>();
        for (PropertyReview r : reviewEntities) {
            String adminName = (r.getAdmin() != null && r.getAdmin().getFullName() != null)
                    ? r.getAdmin().getFullName()
                    : "Admin";
            reviewItems.add(new AdminReviewItem(
                    r.getReviewId(),
                    r.getDecision() != null ? r.getDecision().name() : "—",
                    firstNonBlank(r.getReason(), "No note provided"),
                    adminName,
                    r.getReviewedAt() != null ? r.getReviewedAt().format(dateTimeFmt) : "—"));
        }

        String latestReviewLabel = reviewItems.isEmpty()
                ? ""
                : reviewItems.get(0).decision() + " · " + reviewItems.get(0).reviewedLabel();

        String createdLabel = formatRelativeTime(p.getCreatedAt());
        String updatedLabel = p.getUpdatedAt() != null ? p.getUpdatedAt().format(dateFmt) : "—";

        return new AdminPropertyDetail(
                p.getPropertyId(),
                p.getTitle(),
                firstNonBlank(p.getPropertyType(), "Property"),
                listingType,
                priceLabel,
                depositLabel,
                p.getMinimumLease(),
                p.getAvailableFrom(),
                firstNonBlank(p.getAddress(), ""),
                firstNonBlank(p.getCity(), ""),
                firstNonBlank(p.getTownship(), ""),
                firstNonBlank(p.getRegion(), ""),
                p.getBedrooms(),
                p.getBathrooms(),
                areaLabel,
                firstNonBlank(p.getDescription(), "No description provided."),
                p.getApprovalStatus() != null ? p.getApprovalStatus().name() : "PENDING",
                p.getAvailabilityStatus() != null ? p.getAvailabilityStatus().name() : "AVAILABLE",
                createdLabel,
                updatedLabel,
                seller != null ? seller.getUserId() : null,
                seller != null ? firstNonBlank(seller.getFullName(), "Seller") : "Seller",
                seller != null ? firstNonBlank(seller.getEmail(), "—") : "—",
                seller != null ? firstNonBlank(seller.getPhone(), "—") : "—",
                seller != null && seller.getStatus() != null ? seller.getStatus().name() : "ACTIVE",
                imageUrls,
                features,
                reviewItems,
                latestReviewLabel);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminReportsView getReportsView(String statusFilter) {
        String normalizedFilter = (statusFilter == null || statusFilter.isBlank())
                ? "open"
                : statusFilter.trim().toLowerCase(Locale.ROOT);
        boolean showResolved = "resolved".equals(normalizedFilter);

        long pendingBadge = propertyRepository.countByApprovalStatus(PropertyApprovalStatus.PENDING);

        List<PropertyReport> openReports = propertyReportRepository
                .findByStatusOrderByCreatedAtAsc(PropertyReportStatus.OPEN);
        Map<Long, List<PropertyReport>> openGrouped = groupReportsByProperty(openReports);

        List<PropertyReport> resolvedReports = propertyReportRepository
                .findByStatusInOrderByCreatedAtDesc(List.of(PropertyReportStatus.DISMISSED, PropertyReportStatus.REMOVED));
        Map<Long, List<PropertyReport>> resolvedGrouped = groupReportsByProperty(resolvedReports);

        Map<Long, List<PropertyReport>> targetMap = showResolved ? resolvedGrouped : openGrouped;
        List<AdminReportRow> rows = new ArrayList<>();
        int index = 0;
        for (Map.Entry<Long, List<PropertyReport>> entry : targetMap.entrySet()) {
            List<PropertyReport> group = entry.getValue();
            PropertyReport latest = group.stream()
                    .max(Comparator.comparing(r -> r.getCreatedAt() != null ? r.getCreatedAt() : LocalDateTime.MIN))
                    .orElse(group.get(0));

            Property prop = latest.getProperty();
            String propTitle = prop != null ? firstNonBlank(prop.getTitle(), "Property listing") : "Property listing";
            String sellerName = (prop != null && prop.getSeller() != null && prop.getSeller().getFullName() != null)
                    ? prop.getSeller().getFullName()
                    : "Seller";
            String propType = prop != null ? firstNonBlank(prop.getPropertyType(), "Property") : "Property";

            String reasonLabel = firstNonBlank(latest.getReason(), "Flagged for review");
            String descText = firstNonBlank(latest.getDescription(), "");
            String descriptionQuote = descText.isBlank() ? "" : "\"" + descText + "\"";

            String reporterPrimary = (latest.getReporter() != null && latest.getReporter().getFullName() != null)
                    ? latest.getReporter().getFullName()
                    : "Buyer";
            long extraCount = Math.max(0, group.size() - 1);
            String reporterExtra = extraCount > 0 ? "+" + extraCount : "";

            LocalDateTime latestTime = showResolved && latest.getResolvedAt() != null
                    ? latest.getResolvedAt()
                    : latest.getCreatedAt();
            String latestLabel = formatReportRelativeTime(latestTime);

            PropertyReportStatus st = latest.getStatus() != null ? latest.getStatus() : PropertyReportStatus.OPEN;
            String resolutionLabel = switch (st) {
                case OPEN -> "Open";
                case DISMISSED -> "Dismissed";
                case REMOVED -> "Removed";
            };

            rows.add(new AdminReportRow(
                    entry.getKey(),
                    propTitle,
                    sellerName,
                    reasonLabel,
                    descriptionQuote,
                    group.size(),
                    reporterPrimary,
                    reporterExtra,
                    latestLabel,
                    resolutionLabel,
                    st.name().toLowerCase(Locale.ROOT),
                    st == PropertyReportStatus.OPEN,
                    pickThumbType(propType, index++)));
        }

        return new AdminReportsView(
                openGrouped.size(),
                resolvedGrouped.size(),
                pendingBadge,
                showResolved ? "resolved" : "open",
                rows);
    }

    @Override
    @Transactional
    public void dismissReportsForProperty(Long propertyId, Long adminId) {
        List<PropertyReport> openReports = propertyReportRepository
                .findByPropertyPropertyIdAndStatus(propertyId, PropertyReportStatus.OPEN);
        User admin = adminId != null ? userRepository.findById(adminId).orElse(null) : null;
        LocalDateTime now = LocalDateTime.now();
        for (PropertyReport report : openReports) {
            report.setStatus(PropertyReportStatus.DISMISSED);
            report.setAdmin(admin);
            report.setAdminNote("Dismissed by administrator — listing kept live.");
            report.setResolvedAt(now);
            propertyReportRepository.save(report);
        }
    }

    @Override
    @Transactional
    public void removeReportedProperty(Long propertyId, Long adminId, String adminNote) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        property.setAvailabilityStatus(PropertyAvailabilityStatus.HIDDEN);
        property.setApprovalStatus(PropertyApprovalStatus.REJECTED);
        propertyRepository.save(property);

        List<PropertyReport> openReports = propertyReportRepository
                .findByPropertyPropertyIdAndStatus(propertyId, PropertyReportStatus.OPEN);
        User admin = adminId != null ? userRepository.findById(adminId).orElse(null) : null;
        LocalDateTime now = LocalDateTime.now();
        String note = (adminNote != null && !adminNote.isBlank())
                ? adminNote.trim()
                : "Listing removed by administrator due to reports.";
        for (PropertyReport report : openReports) {
            report.setStatus(PropertyReportStatus.REMOVED);
            report.setAdmin(admin);
            report.setAdminNote(note);
            report.setResolvedAt(now);
            propertyReportRepository.save(report);
        }
    }

    private Map<Long, List<PropertyReport>> groupReportsByProperty(List<PropertyReport> reports) {
        Map<Long, List<PropertyReport>> grouped = new LinkedHashMap<>();
        for (PropertyReport report : reports) {
            Long propId = report.getProperty() != null ? report.getProperty().getPropertyId() : report.getReportId();
            grouped.computeIfAbsent(propId, k -> new ArrayList<>()).add(report);
        }
        return grouped;
    }

    private String formatReportRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Recently";
        long days = Duration.between(dateTime, LocalDateTime.now()).toDays();
        if (days <= 0) return "Today";
        if (days == 1) return "Yesterday";
        return days + " days ago";
    }

    @Override
    @Transactional
    public void approveProperty(Long propertyId) {
        approveProperty(propertyId, null);
    }

    @Override
    @Transactional
    public void approveProperty(Long propertyId, Long adminId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        property.setApprovalStatus(PropertyApprovalStatus.APPROVED);
        propertyRepository.save(property);

        if (adminId != null) {
            userRepository.findById(adminId).ifPresent(admin -> {
                PropertyReview review = new PropertyReview();
                review.setProperty(property);
                review.setAdmin(admin);
                review.setDecision(PropertyReviewDecision.APPROVED);
                review.setReason("Approved by administrator");
                propertyReviewRepository.save(review);
            });
        }
    }

    @Override
    @Transactional
    public void rejectProperty(Long propertyId) {
        rejectProperty(propertyId, null, null);
    }

    @Override
    @Transactional
    public void rejectProperty(Long propertyId, Long adminId, String reason) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        property.setApprovalStatus(PropertyApprovalStatus.REJECTED);
        propertyRepository.save(property);

        if (adminId != null) {
            userRepository.findById(adminId).ifPresent(admin -> {
                PropertyReview review = new PropertyReview();
                review.setProperty(property);
                review.setAdmin(admin);
                review.setDecision(PropertyReviewDecision.REJECTED);
                String trimmed = reason == null ? null : reason.trim();
                review.setReason((trimmed == null || trimmed.isEmpty()) ? "Rejected by administrator" : trimmed);
                propertyReviewRepository.save(review);
            });
        }
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, Long currentAdminId, UserStatus newStatus) {
        updateUserStatus(userId, currentAdminId, newStatus, null);
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, Long currentAdminId, UserStatus newStatus, String reason) {
        if (currentAdminId != null && currentAdminId.equals(userId)) {
            throw new IllegalArgumentException("You cannot modify your own account status");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found"));
        UserStatus previousStatus = user.getStatus();
        user.setStatus(newStatus);
        userRepository.save(user);

        if (currentAdminId != null) {
            userRepository.findById(currentAdminId).ifPresent(admin -> {
                UserStatusHistory history = new UserStatusHistory();
                history.setUser(user);
                history.setAdmin(admin);
                history.setPreviousStatus(previousStatus != null ? previousStatus : UserStatus.ACTIVE);
                history.setNewStatus(newStatus);
                String trimmedReason = reason == null ? null : reason.trim();
                history.setReason((trimmedReason == null || trimmedReason.isEmpty()) ? null : trimmedReason);
                userStatusHistoryRepository.save(history);
            });
        }
    }

    private long countDistinctReportedProperties() {
        List<PropertyReport> openReports = propertyReportRepository
                .findByStatusOrderByCreatedAtAsc(PropertyReportStatus.OPEN);
        return openReports.stream()
                .map(r -> r.getProperty() != null ? r.getProperty().getPropertyId() : r.getReportId())
                .distinct()
                .count();
    }

    private int statusSortOrder(PropertyApprovalStatus status) {
        if (status == PropertyApprovalStatus.PENDING) return 0;
        if (status == PropertyApprovalStatus.APPROVED) return 1;
        return 2;
    }

    private String pickThumbType(String propType, int index) {
        String lower = propType == null ? "" : propType.toLowerCase(Locale.ROOT);
        if (lower.contains("commercial")) return "commercial";
        if (lower.contains("land")) return "land";
        if (lower.contains("apartment") || lower.contains("condo")) return "apartment";
        if (lower.contains("house") || lower.contains("villa")) return index % 2 == 0 ? "cottage" : "modern";
        return "townhouse";
    }

    private String buildActivityText(User u) {
        if (u.getStatus() == UserStatus.SUSPENDED) {
            return "Suspended " + formatRelativeTime(u.getUpdatedAt() != null ? u.getUpdatedAt() : u.getCreatedAt());
        }
        if (u.getStatus() == UserStatus.DEACTIVATED) {
            return "Deactivated";
        }
        if (u.getRole() != null && u.getRole() == UserRole.ADMIN) {
            return "—";
        }
        if (u.getRole() != null && u.getRole() == UserRole.SELLER) {
            long props = propertyRepository.countBySeller(u);
            long reports = propertyReportRepository.countByPropertySellerAndStatus(u, PropertyReportStatus.OPEN);
            String propPart = props + (props == 1 ? " property" : " properties");
            if (reports > 0) {
                return propPart + " · " + reports + (reports == 1 ? " report" : " reports");
            }
            return propPart;
        }
        long inquiries = inquiryRepository.countByBuyer(u);
        long apps = rentalApplicationRepository.countByBuyer(u);
        return inquiries + (inquiries == 1 ? " inquiry" : " inquiries")
                + " · " + apps + (apps == 1 ? " application" : " applications");
    }

    private String formatPriceMain(BigDecimal price, boolean isRent) {
        if (price == null) return "—";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        return "MMK " + nf.format(price) + (isRent ? " /mo" : "");
    }

    private String formatLakhsSub(BigDecimal price, boolean isRent) {
        if (price == null) return "";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        BigDecimal lakhs = price.divide(ONE_LAKH, 0, RoundingMode.HALF_UP);
        return nf.format(lakhs) + " lakhs" + (isRent ? " /mo" : "");
    }

    private String formatPriceWithLakhs(BigDecimal price) {
        if (price == null) return "Price on request";
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        BigDecimal lakhs = price.divide(ONE_LAKH, 0, RoundingMode.HALF_UP);
        return "MMK " + nf.format(price) + " (" + nf.format(lakhs) + " lakhs)";
    }

    private String formatListingType(String listingType) {
        if (listingType == null || listingType.isBlank()) return "For sale";
        return listingType.toLowerCase(Locale.ROOT).contains("rent") ? "For rent" : "For sale";
    }

    private String formatRoleLabel(UserRole role) {
        if (role == null) return "Buyer / Tenant";
        return switch (role) {
            case ADMIN -> "Admin";
            case SELLER -> "Seller";
            case BUYER -> "Buyer / Tenant";
        };
    }

    private String formatStatusLabel(UserStatus status) {
        if (status == null) return "Active";
        return switch (status) {
            case ACTIVE -> "Active";
            case SUSPENDED -> "Suspended";
            case DEACTIVATED -> "Deactivated";
        };
    }

    private String formatRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) return "recently";
        long days = Duration.between(dateTime, LocalDateTime.now()).toDays();
        if (days <= 0) return "today";
        if (days == 1) return "1 day ago";
        return days + " days ago";
    }

    private String extractInitials(String nameOrEmail) {
        if (nameOrEmail == null || nameOrEmail.isBlank()) return "U";
        String clean = nameOrEmail.trim();
        int atIdx = clean.indexOf('@');
        String base = atIdx > 0 ? clean.substring(0, atIdx) : clean;
        String[] parts = base.split("[\\s._-]+");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return base.substring(0, Math.min(2, base.length())).toUpperCase();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }
}
