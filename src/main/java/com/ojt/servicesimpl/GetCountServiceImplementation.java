package com.ojt.servicesimpl;

// import com.ojt.model.PropertyReport;
import com.ojt.repo.PropertyReportRepository;
import com.ojt.repo.PropertyRepository;
import com.ojt.repo.UserRepository;
import com.ojt.repo.UserStatusHistoryRepository;
import com.ojt.services.GetCountService;
import org.springframework.stereotype.Service;

@Service
public class GetCountServiceImplementation implements GetCountService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final UserStatusHistoryRepository userStatusHistoryRepository;
    private final PropertyReportRepository propertyReportRepository;

    public GetCountServiceImplementation (
    UserRepository userRepository, PropertyRepository propertyRepository,
    UserStatusHistoryRepository userStatusHistoryRepository,
    PropertyReportRepository propertyReportRepository
    ){
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
        this.userStatusHistoryRepository = userStatusHistoryRepository;
        this.propertyReportRepository = propertyReportRepository;
    }

    public long getUserCount() {
        return userRepository.count();
    }

    public long getUserHistoryCount() {
        return userStatusHistoryRepository.count();
    }

    public long getPropertyCount() {
        return propertyRepository.count();
    }

    public long getPropertyRepostCount() {
        return propertyReportRepository.count();
    }
}
