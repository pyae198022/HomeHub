package com.ojt.repo;

import com.ojt.enums.InquiryStatus;
import com.ojt.model.Inquiry;
import com.ojt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    long countByBuyer(User buyer);

    long countByPropertySellerUserId(Long sellerId);

    long countByPropertySellerUserIdAndStatus(Long sellerId, InquiryStatus status);
}
