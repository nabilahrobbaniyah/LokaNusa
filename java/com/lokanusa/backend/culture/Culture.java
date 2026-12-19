package com.lokanusa.backend.culture;

import com.lokanusa.backend.review.ReviewableContent;
import com.lokanusa.backend.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "culture")
@NamedQuery(
        name = "Culture.findApprovedCultureLocations",
        query = "SELECT c FROM Culture c WHERE c.status = com.lokanusa.backend.culture.ContentStatus.APPROVED"
)
public class Culture extends ReviewableContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(length = 5000)
    private String description;

    private String category;

    private String location;

    @Column(name = "image_path")
    private String imagePath;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contributor_id")
    private User contributor;

    @Override
    public String getReviewTitle() {
        return this.title;
    }
}