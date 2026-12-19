package com.lokanusa.backend.forum;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ForumLikeRepository
        extends JpaRepository<ForumLike, Integer> {

    boolean existsByPostIdAndUserId(
            Integer postId,
            Integer userId
    );

    long countByPostId(
            Integer postId
    );

    void deleteByPostIdAndUserId(
            Integer postId,
            Integer userId
    );

    void deleteByPostId(Integer postId);

}