package com.lokanusa.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);

    @Query(value = """
        SELECT COUNT(*)
        FROM users
        WHERE DATE(created_at) = CURDATE() - INTERVAL ?1 DAY
        """, nativeQuery = true)
    Long countUserByDayAgo(Integer dayAgo);

}