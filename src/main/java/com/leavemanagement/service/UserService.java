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

        User user = new User(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                hashedPassword,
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