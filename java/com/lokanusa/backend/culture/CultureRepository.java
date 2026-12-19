package com.lokanusa.backend.culture;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import com.lokanusa.backend.user.User;


public interface CultureRepository
        extends JpaRepository<Culture, Integer> {


    List<Culture> findByStatus(
            ContentStatus status
    );
    List<Culture> findByTitleContainingIgnoreCase(
            String keyword
    );

    long countByContributor(User contributor);

    long countByContributorAndStatus(
            User contributor,
            ContentStatus status
    );

    long countByStatus(
            ContentStatus status
    );


    List<Culture> findByStatusAndTitleContainingIgnoreCase(
            ContentStatus status,
            String keyword
    );

    List<Culture> findByContributor(
            User contributor
    );

    Optional<Culture> findTopByStatusOrderByIdDesc(
            ContentStatus status
    );

}

