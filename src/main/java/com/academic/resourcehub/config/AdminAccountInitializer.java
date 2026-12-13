
package com.academic.resourcehub.config;

import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String adminEmail = System.getenv("ADMIN_EMAIL");
        String adminPassword = System.getenv("ADMIN_PASSWORD");

        if (adminEmail == null || adminPassword == null ||
                adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println(
                    "Admin account not initialized. Admin credentials are not configured."
            );
            return;
        }

        if (adminPassword.length() < 12) {
            System.out.println(
                    "Admin account not initialized. Password must contain at least 12 characters."
            );
            return;
        }

        adminEmail = adminEmail.trim().toLowerCase();

        if (userRepository.existsByEmail(adminEmail)) {
            System.out.println("Admin account already exists.");
            return;
        }

        User admin = new User();

        admin.setFullName("System Administrator");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(User.Role.ADMIN);

        userRepository.save(admin);

        System.out.println("Administrator account created successfully.");
    }
}
