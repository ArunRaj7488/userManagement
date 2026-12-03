
package com.example.usermanagement.repository;

import com.example.usermanagement.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email and load role simultaneously
    @EntityGraph(attributePaths = "role")
    Optional<User> findByEmail(String email);

    // Check whether email already exists
    boolean existsByEmail(String email);

    // Find users by role ID
    List<User> findByRole_Id(Long roleId);

    // Find users by role ID using JOIN FETCH
    @Query("""
        SELECT u FROM User u
        JOIN FETCH u.role
        WHERE u.role.id = :roleId
    """)
    List<User> findUsersWithRole(@Param("roleId") Long roleId);

}
