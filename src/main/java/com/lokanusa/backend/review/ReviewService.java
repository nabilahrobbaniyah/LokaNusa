package com.lokanusa.backend.review;

import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    public void approve(
            Reviewable item
    ){

        item.approve();
    }

    public void reject(
            Reviewable item
    ){

        item.reject();
    }

    public void requestRevision(
            Reviewable item,
            String notes
    ){

        item.requestRevision(
                notes
        );
    }
}