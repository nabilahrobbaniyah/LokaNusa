package com.lokanusa.backend.forum;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "forum_category")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ForumCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(length = 1000)
    private String description;
}