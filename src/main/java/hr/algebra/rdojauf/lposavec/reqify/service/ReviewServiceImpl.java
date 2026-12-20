package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationReviewRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.ReviewStatus;
import hr.algebra.rdojauf.lposavec.reqify.enums.ReviewType;
import hr.algebra.rdojauf.lposavec.reqify.model.ApplicationReview;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {
    private final ApplicationReviewRepository repository;
    private final ApplicationRepository applicationRepository;

    public ReviewServiceImpl(ApplicationReviewRepository repository, ApplicationRepository applicationRepository) {
        this.repository = repository;
        this.applicationRepository = applicationRepository;
    }

    @Override
    public List<ReviewDto> getAll() {
        return repository.findAll().stream().map(review -> new ReviewDto(
                review.getId(),
                review.getApplication() == null ? null : review.getApplication().getId(),
                review.getType().name(),
                review.getStatus().name(),
                review.getNotes())).toList();
    }

    @Override
    public ReviewDto getById(Integer id) {
        return repository.findById(id).map(review -> new ReviewDto(
                        review.getId(),
                        review.getApplication() == null ? null : review.getApplication().getId(),
                        review.getType().name(),
                        review.getStatus().name(),
                        review.getNotes()))
                .orElseThrow(() -> new EntityNotFoundException("Review not found: " + id));
    }

    @Override
    public ReviewDto save(ReviewDto dto) {
        ApplicationReview review = new ApplicationReview();
        review.setApplication(applicationRepository.findById(dto.applicationId())
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + dto.applicationId())));
        review.setReviewerUserId(1);
        review.setType(ReviewType.valueOf(dto.type()));
        review.setStatus(ReviewStatus.valueOf(dto.status()));
        review.setNotes(dto.notes());
        review.setCreatedAt(Instant.now());
        return toDto(repository.save(review));
    }

    @Override
    public ReviewDto update(Integer id, ReviewDto dto) {
        ApplicationReview review = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found: " + id));
        review.setType(ReviewType.valueOf(dto.type()));
        review.setStatus(ReviewStatus.valueOf(dto.status()));
        review.setNotes(dto.notes());
        return toDto(repository.save(review));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Review not found: " + id);
        }
        repository.deleteById(id);
    }

    private ReviewDto toDto(ApplicationReview review) {
        return new ReviewDto(
                review.getId(),
                review.getApplication().getId(),
                review.getType().name(),
                review.getStatus().name(),
                review.getNotes());
    }
}
