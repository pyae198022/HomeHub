package com.ojt.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import com.ojt.enums.UserStatus;
import com.ojt.repo.UserRepository;
import com.ojt.repo.UserStatusHistoryRepository;
import com.ojt.security.CustomUserDetailsService;
import com.ojt.servicesimpl.AuthServiceImpl;
import java.util.Locale;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            CustomUserDetailsService users,
                                            PersistentTokenRepository rememberMeTokens,
                                            SecurityContextRepository securityContextRepository,
                                            UserRepository userRepository,
                                            UserStatusHistoryRepository userStatusHistoryRepository) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/buyer", "/buyer/dashboard", "/property/details/**", "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/reset-password", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/seller/**").hasRole("SELLER")
                .anyRequest().authenticated())
            .securityContext(context -> context.securityContextRepository(securityContextRepository))
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .usernameParameter("email")
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
                    boolean isSeller = authentication.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_SELLER".equals(a.getAuthority()));
                    String target = isAdmin ? "/admin/dashboard" : (isSeller ? "/seller/dashboard" : "/buyer");
                    response.sendRedirect(request.getContextPath() + target);
                })
                .failureHandler((request, response, exception) -> {
                    if (exception instanceof DisabledException || exception instanceof LockedException) {
                        String email = request.getParameter("email");
                        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
                        String msg = userRepository.findByEmail(normalized)
                                .filter(u -> u.getStatus() == UserStatus.SUSPENDED || u.getStatus() == UserStatus.DEACTIVATED)
                                .map(u -> AuthServiceImpl.formatRestrictionMessage(u, userStatusHistoryRepository))
                                .orElse("Your account is restricted and cannot sign in. Please contact support.");
                        request.getSession(true).setAttribute("LOGIN_ERROR_MESSAGE", msg);
                        response.sendRedirect(request.getContextPath() + "/auth/login?restricted");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/auth/login?error");
                    }
                }))
             .rememberMe(remember -> remember
                .tokenRepository(rememberMeTokens)
                .key("8JuO3zhzUZTlgAMTyJk6jGt5ZVhU5HVlaKlbDQm3Oqk=")                   
                .tokenValiditySeconds(7 * 24 * 60 * 60) 
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/buyer")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID", "remember-me"));
        return http.build();
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService users,
                                                       org.springframework.security.crypto.password.PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

   	@Bean
	PersistentTokenRepository tokenRepository(DataSource datasource) {
		
		var bean = new JdbcTokenRepositoryImpl();
		bean.setDataSource(datasource);
		// persistent_logins already exists; Spring's default CREATE would fail on restart.
		bean.setCreateTableOnStartup(false);
		return bean;
	}
}
