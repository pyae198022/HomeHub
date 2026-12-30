-- HomeHub sample test seed data (idempotent for MySQL)
-- Password for all seeded non-admin users: Password@123
-- BCrypt hash: $2a$10$Typ5vpnZiPaGolEO/Gp8r.yBDLnli9IDL6LTij9PEVfmwEZ5Xa9Le

-- 1. Seed test users (Admin is also created by AppAdminInitializer)
INSERT IGNORE INTO users (full_name, email, phone, password, role, status, created_at, updated_at)
VALUES
  ('Sarah Mitchell', 'seller@homehub.test', '09450112233', '$2a$10$Typ5vpnZiPaGolEO/Gp8r.yBDLnli9IDL6LTij9PEVfmwEZ5Xa9Le', 'SELLER', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 45 DAY), NOW()),
  ('David Chen', 'seller2@homehub.test', '09450445566', '$2a$10$Typ5vpnZiPaGolEO/Gp8r.yBDLnli9IDL6LTij9PEVfmwEZ5Xa9Le', 'SELLER', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 35 DAY), NOW()),
  ('Emma Johnson', 'buyer@homehub.test', '09555010303', '$2a$10$Typ5vpnZiPaGolEO/Gp8r.yBDLnli9IDL6LTij9PEVfmwEZ5Xa9Le', 'BUYER', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
  ('Ko Thura', 'kothura@homehub.test', '09777889900', '$2a$10$Typ5vpnZiPaGolEO/Gp8r.yBDLnli9IDL6LTij9PEVfmwEZ5Xa9Le', 'BUYER', 'SUSPENDED', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 2. Seed properties (only insert if title does not already exist)
INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Sunny Family Home with Garden', 'House', 'SALE', 485000000.00,
       '128 Thiri Mingalar Street', 'Yangon', 'Mayangone', 'Yangon', 4, 3, 2350.00,
       'A bright four-bedroom home on a quiet tree-lined street, close to schools and parks.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 14 DAY), NOW()
FROM users u WHERE u.email = 'seller@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Sunny Family Home with Garden');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Luxury Golden Valley Villa', 'House', 'SALE', 1250000000.00,
       '42 Golden Valley Road', 'Yangon', 'Bahan', 'Yangon', 5, 5, 4680.00,
       'Architectural residence tucked inside Golden Valley with expansive living spaces and courtyard.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 12 DAY), NOW()
FROM users u WHERE u.email = 'seller2@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Luxury Golden Valley Villa');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Colonial-Era Bungalow', 'House', 'SALE', 612000000.00,
       '18 Circular Road', 'Pyin Oo Lwin', 'Pyin Oo Lwin', 'Mandalay Region', 3, 2, 2920.00,
       'Restored heritage bungalow surrounded by mature pines and teak flooring throughout.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()
FROM users u WHERE u.email = 'seller@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Colonial-Era Bungalow');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Two-Acre Building Lot', 'Land', 'SALE', 145000000.00,
       'Kalaw Road', 'Taunggyi', 'Kalaw', 'Shan', 0, 0, 87120.00,
       'Elevated freehold plot with panoramic valley views and roadside frontage.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 9 DAY), NOW()
FROM users u WHERE u.email = 'seller@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Two-Acre Building Lot');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Bright City Apartment', 'Apartment', 'SALE', 328000000.00,
       '77 Inya Road', 'Yangon', 'Kamayut', 'Yangon', 2, 2, 1420.00,
       'Sunlit corner apartment overlooking tree canopies near Inya Lake.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()
FROM users u WHERE u.email = 'seller2@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Bright City Apartment');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Quiet Bahan City Condo', 'Condo', 'RENT', 4500000.00,
       '15 Kabar Aye Pagoda Road', 'Yangon', 'Bahan', 'Yangon', 2, 2, 1380.00,
       'Fully furnished condominium with pool, gym, and 24-hour concierge.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 7 DAY), NOW()
FROM users u WHERE u.email = 'seller@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Quiet Bahan City Condo');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Garden Lane Rental Home', 'House', 'RENT', 2800000.00,
       '24 73rd Street', 'Mandalay', 'Chanayethazan', 'Mandalay', 3, 2, 1950.00,
       'Comfortable family rental home with shaded front yard and modern kitchen.',
       'APPROVED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW()
FROM users u WHERE u.email = 'seller2@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Garden Lane Rental Home');

-- Pending properties (shown in Admin dashboard & properties queue)
INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Warehouse with Office Suite', 'Commercial', 'SALE', 890000000.00,
       'Industrial Zone 1', 'Mandalay', 'Pyigyitagon', 'Mandalay', 0, 2, 6500.00,
       'Spacious commercial warehouse with attached two-story office suite.',
       'PENDING', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()
FROM users u WHERE u.email = 'seller2@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Warehouse with Office Suite');

INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Renovated Townhouse', 'House', 'SALE', 398000000.00,
       '12 Shwe Pyi Road', 'Naypyidaw', 'Zabuthiri', 'Naypyidaw', 3, 3, 2100.00,
       'Freshly renovated townhouse with gated parking and quiet neighborhood.',
       'PENDING', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()
FROM users u WHERE u.email = 'seller@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Renovated Townhouse');

-- Rejected property
INSERT INTO properties (seller_id, title, property_type, listing_type, price, address, city, township, region, bedrooms, bathrooms, area_sqft, description, approval_status, availability_status, created_at, updated_at)
SELECT u.user_id, 'Old Shophouse Plot', 'Commercial', 'SALE', 210000000.00,
       '88 Merchant Street', 'Yangon', 'Kyauktada', 'Yangon', 0, 1, 1200.00,
       'Listing missing ownership verification photos.',
       'REJECTED', 'AVAILABLE', DATE_SUB(NOW(), INTERVAL 11 DAY), NOW()
FROM users u WHERE u.email = 'seller2@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM properties p WHERE p.title = 'Old Shophouse Plot');

-- 3. Seed open property reports
INSERT INTO property_reports (property_id, reporter_id, reason, description, status, created_at)
SELECT p.property_id, u.user_id, 'Price looks fake', 'Listed price differs from advertised banner.', 'OPEN', DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM properties p JOIN users u ON u.email = 'buyer@homehub.test'
WHERE p.title = 'Luxury Golden Valley Villa'
  AND NOT EXISTS (SELECT 1 FROM property_reports r WHERE r.property_id = p.property_id AND r.reason = 'Price looks fake');

INSERT INTO property_reports (property_id, reporter_id, reason, description, status, created_at)
SELECT p.property_id, u.user_id, 'Already rented', 'Called the owner and this unit was already leased.', 'OPEN', DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM properties p JOIN users u ON u.email = 'buyer@homehub.test'
WHERE p.title = 'Quiet Bahan City Condo'
  AND NOT EXISTS (SELECT 1 FROM property_reports r WHERE r.property_id = p.property_id AND r.reason = 'Already rented');

-- 4. Seed sample buyer inquiries & rental application
INSERT INTO inquiries (buyer_id, property_id, message, status, created_at, updated_at)
SELECT u.user_id, p.property_id, 'Hi, is the garden fenced and is the price negotiable?', 'WAITING', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()
FROM users u JOIN properties p ON p.title = 'Sunny Family Home with Garden'
WHERE u.email = 'buyer@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM inquiries i WHERE i.buyer_id = u.user_id AND i.property_id = p.property_id);

INSERT INTO rental_applications (buyer_id, property_id, occupation, monthly_income, move_in_date, lease_length, people_moving_in, message, status, created_at, updated_at)
SELECT u.user_id, p.property_id, 'Software Engineer', 3500000.00, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 12, 2,
       'Looking for a quiet long-term lease.', 'SUBMITTED', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()
FROM users u JOIN properties p ON p.title = 'Quiet Bahan City Condo'
WHERE u.email = 'buyer@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM rental_applications a WHERE a.buyer_id = u.user_id AND a.property_id = p.property_id);

-- 5. Seed suspension history record for Ko Thura
INSERT INTO user_status_history (user_id, admin_id, previous_status, new_status, reason, created_at)
SELECT target.user_id, adm.user_id, 'ACTIVE', 'SUSPENDED', 'Multiple spam inquiries reported by sellers.', DATE_SUB(NOW(), INTERVAL 5 DAY)
FROM users target JOIN users adm ON adm.role = 'ADMIN'
WHERE target.email = 'kothura@homehub.test'
  AND NOT EXISTS (SELECT 1 FROM user_status_history h WHERE h.user_id = target.user_id AND h.new_status = 'SUSPENDED')
LIMIT 1;


-- INSERT INTO inquiries (buyer_id, property_id, message, status, created_at, updated_at)
-- SELECT buyer.user_id, p.property_id, sample.message, 'WAITING', sample.created_at, NOW()
-- FROM (
--     SELECT 'Sunny Family Home with Garden' AS property_title,
--            'Is the garden fenced? I am interested in viewing.' AS message,
--            DATE_SUB(NOW(), INTERVAL 1 DAY) AS created_at
--     UNION ALL
--     SELECT 'Colonial-Era Bungalow',
--            'Could you share more details about the recent restoration?',
--            DATE_SUB(NOW(), INTERVAL 2 DAY)
--     UNION ALL
--     SELECT 'Two-Acre Building Lot',
--            'Is this land available for purchase?',
--            DATE_SUB(NOW(), INTERVAL 3 DAY)
--     UNION ALL
--     SELECT 'Quiet Bahan City Condo',
--            'Can I arrange a viewing this week?',
--            DATE_SUB(NOW(), INTERVAL 4 DAY)
--     UNION ALL
--     SELECT 'Renovated Townhouse',
--            'Is parking included with this property?',
--            DATE_SUB(NOW(), INTERVAL 5 DAY)
-- ) AS sample
-- JOIN users AS buyer ON buyer.email = 'buyer@homehub.test'
-- JOIN users AS seller ON seller.email = 'seller@homehub.test'
-- JOIN properties AS p
--     ON p.title = sample.property_title
--    AND p.seller_id = seller.user_id
-- WHERE NOT EXISTS (
--     SELECT 1
--     FROM inquiries AS existing
--     WHERE existing.buyer_id = buyer.user_id
--       AND existing.property_id = p.property_id
--       AND existing.message = sample.message
-- );

-- SELECT u.full_name, p.title, i.status, i.created_at
-- FROM inquiries i
-- JOIN users u ON u.user_id = i.buyer_id
-- JOIN properties p ON p.property_id = i.property_id
-- WHERE u.email = 'buyer@homehub.test'
-- ORDER BY i.created_at DESC;