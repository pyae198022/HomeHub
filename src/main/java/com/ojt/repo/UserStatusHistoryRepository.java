package com.ojt.repo;

import com.ojt.model.User;
import com.ojt.model.UserStatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStatusHistoryRepository extends JpaRepository<UserStatusHistory, Long> {

    List<UserStatusHistory> findByUserOrderByCreatedAtDesc(User user);
}
