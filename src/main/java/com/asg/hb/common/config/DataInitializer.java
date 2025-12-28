package com.asg.hb.common.config;

import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        // Only create if no users exist
        if (userService.countUsers() == 0) {
            // Create default admin
            userService.registerUser(
                    "system-admin",
                    "System Admin",
                    "system-admin123",
                    "system-admin@example.com",
                    Set.of("ADMIN", "USER")
            );
            System.out.println("✅ Default admin user created");
        }

        // Initialize default roles if they don't exist
        if (roleRepository.count() == 0) {
            roleRepository.saveAll(List.of(
                    new Role("ADMIN"),
                    new Role("USER")
            ));
            System.out.println("✅ Default roles created");
        }
    }
}
