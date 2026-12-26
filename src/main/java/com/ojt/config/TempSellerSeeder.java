package com.ojt.config;

import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TempSellerSeeder implements CommandLineRunner  {
    private final UserRepository userRepository;

    public TempSellerSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        boolean hasSeller = userRepository.findAll().stream()
                .anyMatch(user -> user.getRole() == UserRole.SELLER);

        if (!hasSeller) {
            User seller = new User();
            seller.setFullName("Test Seller");
            seller.setEmail("test.seller@homehub.local");
            seller.setPassword("not-used-yet");    // TODO: login မရှိသေးလို့ ယာယီ (ဒီ user နဲ့ login ဝင်လို့ မရ)
            seller.setRole(UserRole.SELLER);
            seller.setStatus(UserStatus.ACTIVE);
            userRepository.save(seller);
        }
    }
    
}
