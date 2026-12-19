package com.lokanusa.backend.vocabulary;

import com.lokanusa.backend.culture.Culture;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VocabularyService {

    private final VocabularyRepository vocabularyRepository;

    public void save(Vocabulary vocabulary){
        vocabularyRepository.save(vocabulary);
    }

    public List<Vocabulary> getByCulture(Culture culture){
        return vocabularyRepository.findByCulture(culture);
    }
    public List<Vocabulary> getAll(){
        return vocabularyRepository.findAll();
    }
    public Vocabulary getById(Integer id){

        return vocabularyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Vocabulary not found"
                        ));
    }
    public void update(
            Integer id,
            Vocabulary updatedVocabulary
    ){

        Vocabulary vocabulary =
                vocabularyRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Vocabulary not found"
                                ));

        vocabulary.setWord(
                updatedVocabulary.getWord()
        );

        vocabulary.setMeaning(
                updatedVocabulary.getMeaning()
        );

        vocabularyRepository.save(vocabulary);
    }
    public void delete(Integer id){

        vocabularyRepository.deleteById(id);
    }
    public List<Vocabulary> search(String keyword){

        return vocabularyRepository
                .findByWordContainingIgnoreCase(
                        keyword
                );
    }
}