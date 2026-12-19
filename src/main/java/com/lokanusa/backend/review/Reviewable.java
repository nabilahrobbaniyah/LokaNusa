package com.lokanusa.backend.review;

public interface Reviewable {

    void approve();

    void reject();

    void requestRevision(
            String notes
    );
}