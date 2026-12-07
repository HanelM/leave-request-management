package com.leavemanagement.repository;

import com.leavemanagement.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);

    // Add this method to check if a user already exists by email
    boolean existsByEmail(String email);
}