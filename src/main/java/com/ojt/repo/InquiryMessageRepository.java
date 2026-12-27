package com.ojt.repo;

import com.ojt.model.InquiryMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryMessageRepository extends JpaRepository<InquiryMessage, Long> {
}
