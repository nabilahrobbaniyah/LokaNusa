package com.lokanusa.backend.forum;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ForumPostRepository
        extends JpaRepository<ForumPost, Integer> {

    List<ForumPost> findAllByOrderByCreatedAtDesc();

    List<ForumPost> findByCategoryId(Integer categoryId);

    // find posts by author ordered by creation time
    List<ForumPost> findByUserIdOrderByCreatedAtDesc(Integer userId);

    @Query(value = """
            SELECT COUNT(*)
            FROM forum_post
            WHERE DATE(created_at) = CURDATE() - INTERVAL ?1 DAY
            """, nativeQuery = true)
    Long countPostByDayAgo(Integer dayAgo);

    @Query(value = """
            SELECT COUNT(*)
            FROM forum_post
            WHERE DATE(created_at) BETWEEN CURDATE() - INTERVAL 6 DAY AND CURDATE()
            """, nativeQuery = true)
    Long countPostLast7Days();
}
