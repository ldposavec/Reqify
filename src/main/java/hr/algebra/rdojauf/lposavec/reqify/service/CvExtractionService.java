package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.CvExtractionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExtractionCallbackDto;
import hr.algebra.rdojauf.lposavec.reqify.enums.ExtractionStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.CvExtraction;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.CvExtractionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class CvExtractionService {
    private final CvExtractionRepository repository;
    private final ApplicationRepository applicationRepository;

    public CvExtractionService(
            CvExtractionRepository repository,
            ApplicationRepository applicationRepository) {
        this.repository = repository;
        this.applicationRepository = applicationRepository;
    }

    public CvExtractionDto getByApplicationId(Integer applicationId) {
        requireApplication(applicationId);
        return repository.findFirstBySourceDocument_Application_IdOrderByCreatedAtDesc(applicationId)
                .map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No CV extraction found for application: " + applicationId));
    }

    @Transactional
    public CvExtractionDto update(Integer applicationId, String structuredPayload) {
        CvExtraction extraction = getExtraction(applicationId);
        extraction.setStructuredPayload(structuredPayload);
        extraction.setStatus(ExtractionStatus.EDITED);
        extraction.setFailureCode(null);
        extraction.setConfirmedAt(null);
        return toDto(repository.save(extraction));
    }

    @Transactional
    public CvExtractionDto confirm(Integer applicationId) {
        CvExtraction extraction = getExtraction(applicationId);
        if (extraction.getStatus() != ExtractionStatus.EXTRACTED
                && extraction.getStatus() != ExtractionStatus.REVIEW_REQUIRED
                && extraction.getStatus() != ExtractionStatus.EDITED) {
            throw new IllegalStateException("Extraction cannot be confirmed in status " + extraction.getStatus());
        }
        extraction.setStatus(ExtractionStatus.CONFIRMED);
        extraction.setConfirmedAt(Instant.now());
        return toDto(repository.save(extraction));
    }

    @Transactional
    public CvExtractionDto retry(Integer applicationId) {
        CvExtraction extraction = getExtraction(applicationId);
        if (extraction.getStatus() != ExtractionStatus.FAILED) {
            throw new IllegalStateException("Only failed extractions can be retried");
        }
        extraction.setStatus(ExtractionStatus.RETRY_REQUESTED);
        extraction.setCompletedAt(null);
        return toDto(repository.save(extraction));
    }

    @Transactional
    public CvExtractionDto complete(Integer extractionId, ExtractionCallbackDto callback) {
        CvExtraction extraction = getExtractionById(extractionId);
        extraction.setExtractorVersion(callback.extractorVersion());
        extraction.setStructuredPayload(callback.structuredPayload());
        extraction.setFailureCode(null);
        extraction.setStatus(ExtractionStatus.EXTRACTED);
        extraction.setCompletedAt(Instant.now());
        return toDto(repository.save(extraction));
    }

    @Transactional
    public CvExtractionDto fail(Integer extractionId, ExtractionCallbackDto callback) {
        CvExtraction extraction = getExtractionById(extractionId);
        extraction.setExtractorVersion(callback.extractorVersion());
        extraction.setFailureCode(callback.failureCode());
        extraction.setStatus(ExtractionStatus.FAILED);
        extraction.setCompletedAt(Instant.now());
        return toDto(repository.save(extraction));
    }

    private CvExtraction getExtraction(Integer applicationId) {
        requireApplication(applicationId);
        return repository.findFirstBySourceDocument_Application_IdOrderByCreatedAtDesc(applicationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No CV extraction found for application: " + applicationId));
    }

    private CvExtraction getExtractionById(Integer extractionId) {
        return repository.findById(extractionId)
                .orElseThrow(() -> new EntityNotFoundException("CV extraction not found: " + extractionId));
    }

    private void requireApplication(Integer applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new EntityNotFoundException("Application not found: " + applicationId);
        }
    }

    private CvExtractionDto toDto(CvExtraction extraction) {
        return new CvExtractionDto(
                extraction.getId(),
                extraction.getSourceDocument().getId(),
                extraction.getCandidate().getId(),
                extraction.getStatus() == null ? null : extraction.getStatus().name(),
                extraction.getExtractorVersion(),
                extraction.getStructuredPayload(),
                extraction.getFailureCode(),
                extraction.getCreatedAt(),
                extraction.getCompletedAt(),
                extraction.getConfirmedAt());
    }
}
