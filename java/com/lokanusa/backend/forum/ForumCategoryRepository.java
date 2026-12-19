package com.lokanusa.backend.forum;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ForumCategoryRepository
        extends JpaRepository<ForumCategory, Integer> {

    Optional<ForumCategory> findByName(String name);

}