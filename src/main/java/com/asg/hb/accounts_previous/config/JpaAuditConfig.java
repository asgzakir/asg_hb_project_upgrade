package com.asg.hb.accounts_previous.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditConfig {

    @Bean
    public AuditorAware<Long> auditorProvider() {
        return new AuditorAwareImpl();
    }

    public static class AuditorAwareImpl implements AuditorAware<Long> {

        @Override
        public Optional<Long> getCurrentAuditor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated() ||
                    authentication.getPrincipal().equals("anonymousUser")) {
                return Optional.empty();
            }

            // Assuming your UserDetails implementation has getId() method
            // Adjust based on your actual User/UserDetails implementation
            try {
                // If you're storing userId as principal
                if (authentication.getPrincipal() instanceof Long) {
                    return Optional.of((Long) authentication.getPrincipal());
                }
                // If you have custom UserDetails with getId()
                // Uncomment and modify based on your implementation
                // if (authentication.getPrincipal() instanceof UserDetails) {
                //     return Optional.of(((CustomUserDetails) authentication.getPrincipal()).getId());
                // }
            } catch (Exception e) {
                return Optional.empty();
            }

            return Optional.empty();
        }
    }
}