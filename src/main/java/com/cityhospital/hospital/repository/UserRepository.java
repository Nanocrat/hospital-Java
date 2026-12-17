package com.cityhospital.hospital.repository;

import com.cityhospital.hospital.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Admin patient search: name OR email contains the search text.
    // @Query lets us write the query ourselves (JPQL: like SQL, but uses the Java class/field names).
    @Query("SELECT u FROM User u WHERE u.role = 'patient' "
            + "AND (u.fullName LIKE %:text% OR u.email LIKE %:text%) "
            + "ORDER BY u.createdAt DESC")
    List<User> searchPatients(@Param("text") String text);
}
