package com.ojt.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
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

import com.ojt.security.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            CustomUserDetailsService users,
                                            PersistentTokenRepository rememberMeTokens,
                                            SecurityContextRepository securityContextRepository) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/buyer", "/buyer/dashboard", "/auth/login", "/auth/register", "/auth/forgot-password", "/auth/reset-password", "/error", "/css/**", "/js/**", "/images/**", "/uploads/**").permitAll()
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
                    response.sendRedirect(request.getContextPath() + (isAdmin ? "/admin/dashboard" : "/buyer"));
                })
                .failureUrl("/auth/login?error"))
             .rememberMe(remember -> remember
                .tokenRepository(rememberMeTokens)
                .key("mySecretKey123")                 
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
