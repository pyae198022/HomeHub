package com.ojt.config;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
// import org.springframework.context.annotation.PropertySource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.ojt.enums.UserRole;
import com.ojt.enums.UserStatus;
import com.ojt.model.User;
import com.ojt.repo.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
// @PropertySource(value = "classpath:application-local.properties", ignoreResourceNotFound = true)
public class AppAdminInitializer {

	private final UserRepository repo;

	private final PasswordEncoder encoder;

	@Value("${app.admin.name:Admintester}")
	private String name;

	@Value("${app.admin.email:Admin@gmail.com}")
	private String email;

	@Value("${app.admin.password:Admin@123}")
	private String password;

	@Transactional
	@EventListener(classes = ContextRefreshedEvent.class)
	public void init() {

		if (!repo.existsByEmail(email.trim().toLowerCase())) {

			var admin = new User();
			admin.setFullName(name);
			admin.setEmail(email.trim().toLowerCase());
			admin.setRole(UserRole.ADMIN);
			admin.setStatus(UserStatus.ACTIVE);
			admin.setPassword(encoder.encode(password));
			repo.save(admin);
		}
	}
}
