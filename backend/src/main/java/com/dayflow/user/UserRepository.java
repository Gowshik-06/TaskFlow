package com.dayflow.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Lookup by email is intentionally case-insensitive: MySQL's
 * {@code utf8mb4_0900_ai_ci} collation already compares case-insensitively,
 * and the service layer normalizes addresses to lower case on write.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
