package com.lokanusa.backend.forum;

import com.lokanusa.backend.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "forum_post")
public class ForumPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(length = 5000)
    private String content;

    private String imagePath;

    private String mediaPath;

    private String mediaType;

    private Integer likesCount;

    private Integer commentsCount;

    private Boolean pinned;

    private Boolean locked;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private ForumCategory category;

    private LocalDateTime createdAt;
}