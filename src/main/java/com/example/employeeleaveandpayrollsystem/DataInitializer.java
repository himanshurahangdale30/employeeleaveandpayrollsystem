package com.example.employeeleaveandpayrollsystem;

import com.example.employeeleaveandpayrollsystem.model.Role;
import com.example.employeeleaveandpayrollsystem.model.User;
import com.example.employeeleaveandpayrollsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@company.com")
                    .role(Role.ROLE_ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            System.out.println("✅ Admin created! username: admin | password: admin123");
        }

        if (!userRepository.existsByUsername("manager1")) {
            User manager = User.builder()
                    .username("manager1")
                    .password(passwordEncoder.encode("manager123"))
                    .email("manager@company.com")
                    .role(Role.ROLE_MANAGER)
                    .enabled(true)
                    .build();
            userRepository.save(manager);
            System.out.println("✅ Manager created! username: manager1 | password: manager123");
        }
    }
}