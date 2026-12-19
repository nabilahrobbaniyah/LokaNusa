package com.lokanusa.backend.vocabulary;

import com.lokanusa.backend.culture.Culture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VocabularyRepository
        extends JpaRepository<Vocabulary, Integer> {

    List<Vocabulary> findByCulture(Culture culture);

    List<Vocabulary> findByWordContainingIgnoreCase(
            String keyword
    );

}