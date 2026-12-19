package com.lokanusa.backend.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String username;

    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private String fullName;

    @Column(length = 1000)
    private String bio;

    private String interfaceLanguage;

    private String profilePicture;

    // Field untuk EXPERT: spesialisasi bidang keahlian
    private String specialization;

    // Field untuk tracking status blokir akun (untuk ADMIN)
    private Boolean isBlocked;

    private LocalDateTime createdAt;

    
}