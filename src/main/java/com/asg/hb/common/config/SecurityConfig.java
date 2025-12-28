package com.asg.hb.common.config;

import com.asg.hb.admin.security.CustomAuthenticationSuccessHandler;
import com.asg.hb.admin.security.CustomLogoutSuccessHandler;
import com.asg.hb.admin.security.SessionListener;
import com.asg.hb.admin.service.CustomUserDetailsService;
import com.asg.hb.admin.service.UserLoginAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableJpaAuditing
@RequiredArgsConstructor
@EnableCaching
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomLogoutSuccessHandler logoutSuccessHandler;

    /**
     * Configure DaoAuthenticationProvider bean
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Main security filter chain configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationProvider authenticationProvider) throws Exception {

        http
                // 🔹 Authorization Rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/home", "/login", "/register",
                                "/css/**", "/js/**", "/images/**", "/img/**", "/vendor/**",
                                "/webjars/**", "/favicon.ico"
                        ).permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN")
                        .requestMatchers("/generator/**").hasAnyRole("ADMIN")
                        .requestMatchers("/admin/report-templates/**").hasAnyRole("ADMIN")
                        .requestMatchers("/reports/**").hasAnyRole("ADMIN")
                        .anyRequest().authenticated()
                )

                // 🔹 Login Configuration
                .formLogin(form -> form
                        .loginPage("/login")                         // Thymeleaf login page
                        .loginProcessingUrl("/login")                // Login form action
                        .successHandler(successHandler)              // Custom handler for logging
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                // 🔹 Logout Configuration - FIXED
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/api/**",
                                "/admin/roles/menu-assignment/api/**",
                                "/admin/report-templates/**",
                                "/generator/generate"
                        )
                )
                .exceptionHandling(exception -> exception.accessDeniedPage("/access-denied"))
                .authenticationProvider(authenticationProvider);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public ServletListenerRegistrationBean<SessionListener> sessionListener(
            UserLoginAuditService loginAuditService) {
        ServletListenerRegistrationBean<SessionListener> listenerBean =
                new ServletListenerRegistrationBean<>();
        listenerBean.setListener(new SessionListener(loginAuditService));
        return listenerBean;
    }

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(List.of(
                new ConcurrentMapCache("userMenus")
        ));
        return cacheManager;
    }
}