package com.lokanusa.backend.vocabulary;

import com.lokanusa.backend.culture.Culture;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vocabulary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String word;

    private String meaning;

    
    private String audioPath;

    @Column(columnDefinition = "TEXT")
    private String wordEn;

    @Column(columnDefinition = "TEXT")
    private String meaningEn;

    @ManyToOne
    @JoinColumn(name = "culture_id")
    private Culture culture;
}