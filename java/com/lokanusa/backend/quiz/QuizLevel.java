package com.lokanusa.backend.quiz;


import com.lokanusa.backend.user.User;
import jakarta.persistence.*;
import lombok.*;
import com.lokanusa.backend.review.Reviewable;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizLevel
        implements Reviewable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer levelNumber;

    private String title;

    @Column(length = 1000)
    private String description;

    @Column(length = 10000)
    private String material;

    @Column(columnDefinition = "TEXT")
    private String titleEn;

    @Column(columnDefinition = "TEXT")
    private String descriptionEn;

    @Enumerated(EnumType.STRING)
    private QuizStatus status;

    @Column(length = 5000)
    private String reviewNotes;

    @ManyToOne
    @JoinColumn(name = "contributor_id")
    private User contributor;

    @OneToMany(mappedBy = "quizLevel")
    private List<QuizQuestion> questions;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private QuizCategory category;
    @Override
    public void approve(){

        this.status =
                QuizStatus.APPROVED;
    }

    @Override
    public void reject(){

        this.status =
                QuizStatus.REJECTED;
    }

    @Override
    public void requestRevision(
            String notes
    ){

        this.status =
                QuizStatus.REVISION_REQUIRED;

        this.reviewNotes =
                notes;
    }
}