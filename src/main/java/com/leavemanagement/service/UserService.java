package com.leavemanagement.service;

import com.leavemanagement.dto.RegisterRequest;
import com.leavemanagement.dto.UserResponse;
import com.leavemanagement.enums.UserRole;
import com.leavemanagement.model.User;
import com.leavemanagement.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        String profession = (request.getProfession() != null && !request.getProfession().trim().isEmpty())
                ? request.getProfession().trim()
                : "Software Engineer";

        String department = (request.getDepartment() != null && !request.getDepartment().trim().isEmpty())
                ? request.getDepartment().trim()
                : "Engineering";

        User user = new User(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                hashedPassword,
                profession,
                department,
                UserRole.EMPLOYEE
        );

        try {
            User savedUser = userRepository.save(user);
            return convertToResponse(savedUser);

        } catch (DuplicateKeyException exception) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }
    }

    public User authenticate(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Check if user was registered via Google OAuth (empty password)
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new RuntimeException("This account uses Google Sign-In. Please use the Google button.");
        }

        // Verify password hash for local users
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return user;
    }

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}