package com.lokanusa.backend.review;

import com.lokanusa.backend.culture.ContentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class ReviewableContent {

    @Enumerated(EnumType.STRING)
    private ContentStatus status = ContentStatus.PENDING;

    @Column(length = 5000)
    private String reviewNotes;

    public void approve() {
        this.status = ContentStatus.APPROVED;
        this.reviewNotes = null;
    }

    public void reject() {
        this.status = ContentStatus.REJECTED;
    }

    public void requestRevision(String notes) {
        this.status = ContentStatus.REVISION_REQUIRED;
        this.reviewNotes = notes;
    }

    public abstract String getReviewTitle();
}