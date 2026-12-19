package com.lokanusa.backend.culture;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import com.lokanusa.backend.user.User;

@Service
@RequiredArgsConstructor
public class CultureService {

    private final CultureRepository cultureRepository;

    public void create(
            Culture culture,
            User contributor
    ){

        culture.setContributor(
                contributor
        );

        culture.setStatus(
                ContentStatus.PENDING
        );

        culture.setCreatedAt(
                LocalDateTime.now()
        );

        cultureRepository.save(culture);
    }

    public List<Culture> getAll(){
        return cultureRepository.findAll();
    }

    public List<Culture> getByContributor(User contributor){
        return cultureRepository.findByContributor(contributor);
    }

    public Culture getById(Integer id) {
        return cultureRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Culture not found"));
    }

    public Culture getLatestApprovedCulture(){

        return cultureRepository
                .findTopByStatusOrderByIdDesc(
                        ContentStatus.APPROVED
                )
                .orElse(null);
    }

    public List<Culture> getApprovedCultures(){

        return cultureRepository.findByStatus(
                ContentStatus.APPROVED
        );
    }

    public void delete(Integer id) {
        cultureRepository.deleteById(id);
    }

    public void update(Integer id, Culture updatedCulture) {

        Culture culture = cultureRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Culture not found"));

        culture.setTitle(updatedCulture.getTitle());
        culture.setCategory(updatedCulture.getCategory());
        culture.setLocation(updatedCulture.getLocation());
        culture.setDescription(updatedCulture.getDescription());
        culture.setImagePath(updatedCulture.getImagePath());

        // Baru setelah submit status berubah
        culture.setStatus(ContentStatus.PENDING);

        // Hapus catatan revisi lama
        culture.setReviewNotes(null);

        cultureRepository.save(culture);
    }
    public List<Culture> getPendingCultures(){

        return cultureRepository.findByStatus(
                ContentStatus.PENDING
        );
    }
    public void updateStatus(
            Integer cultureId,
            ContentStatus status
    ){

        Culture culture =
                cultureRepository.findById(cultureId)
                        .orElseThrow(() ->
                                new RuntimeException("Culture not found"));

        culture.setStatus(status);

        cultureRepository.save(culture);
    }
    public void requestRevision(
            Integer cultureId,
            String notes
    ){

        Culture culture =
                cultureRepository.findById(cultureId)
                        .orElseThrow(() ->
                                new RuntimeException("Culture not found"));

        culture.setStatus(
                ContentStatus.REVISION_REQUIRED
        );

        culture.setReviewNotes(
                notes
        );

        cultureRepository.save(culture);
    }
    public long countByContributor(
            User contributor
    ){
        return cultureRepository
                .countByContributor(
                        contributor
                );
    }

    public long countByContributorAndStatus(
            User contributor,
            ContentStatus status
    ){
        return cultureRepository
                .countByContributorAndStatus(
                        contributor,
                        status
                );
    }

    public long countByStatus(
            ContentStatus status
    ){
        return cultureRepository
                .countByStatus(status);
    }
    public List<Culture> search(
            String keyword
    ){

        return cultureRepository
                .findByTitleContainingIgnoreCase(
                        keyword
                );
    }
    public List<Culture> searchApproved(
            String keyword
    ){

        return cultureRepository
                .findByStatusAndTitleContainingIgnoreCase(
                        ContentStatus.APPROVED,
                        keyword
                );
    }
}