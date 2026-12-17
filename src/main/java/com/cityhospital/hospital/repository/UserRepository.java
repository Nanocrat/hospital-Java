package com.cityhospital.hospital.repository;

import com.cityhospital.hospital.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA writes the SQL for these methods automatically,
 * just from the method names (findByEmail -> SELECT * FROM users WHERE email = ?).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(String role);

    List<User> findByRoleOrderByCreatedAtDesc(String role);

    // Admin patient search: name OR email contains the search text
    List<User> findByRoleAndFullNameContainingOrRoleAndEmailContainingOrderByCreatedAtDesc(
            String role1, String name, String role2, String email);
}
