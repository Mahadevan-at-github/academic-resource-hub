
package com.academic.resourcehub.service;

import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {

        // Normalize email address
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));

        // Check whether email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                "Email address is already registered!"
            );
        }

        // Prevent users from registering as administrators
        if (user.getRole() == null ||
            user.getRole() == User.Role.ADMIN) {
            throw new IllegalArgumentException(
                "Invalid account role!"
            );
        }

        // Encrypt password before saving
        user.setPassword(
            passwordEncoder.encode(user.getPassword())
        );

        // Save user in database
        return userRepository.save(user);
    }
}
