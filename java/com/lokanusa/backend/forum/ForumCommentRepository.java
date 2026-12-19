package com.lokanusa.backend.forum;

import com.lokanusa.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ForumCommentRepository
        extends JpaRepository<ForumComment,Integer> {

    List<ForumComment>
    findByPostIdOrderByCreatedAtAsc(Integer postId);

    void deleteByPostId(Integer postId);

    long countByUser(
            User user
    );

    List<ForumComment> findTop5ByUserOrderByCreatedAtDesc(
            User user
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM forum_comment
            WHERE DATE(created_at) = CURDATE() - INTERVAL ?1 DAY
            """, nativeQuery = true)
    Long countCommentByDayAgo(Integer dayAgo);
}