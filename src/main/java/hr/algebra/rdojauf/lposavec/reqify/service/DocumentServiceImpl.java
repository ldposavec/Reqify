package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDownloadDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SecurityScanResultDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.CandidateRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.DocumentRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.DocumentStatus;
import hr.algebra.rdojauf.lposavec.reqify.enums.DocumentType;
import hr.algebra.rdojauf.lposavec.reqify.model.Document;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaTypeFactory;

import java.util.List;
import java.time.Instant;
import java.util.Locale;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;
    private final ApplicationRepository applicationRepository;
    private final CandidateRepository candidateRepository;

    public DocumentServiceImpl(
            DocumentRepository repository,
            ApplicationRepository applicationRepository,
            CandidateRepository candidateRepository) {
        this.repository = repository;
        this.applicationRepository = applicationRepository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public List<DocumentDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<DocumentDto> getByApplicationId(Integer applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new EntityNotFoundException("Application not found: " + applicationId);
        }
        return repository.findAllByApplication_Id(applicationId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public DocumentDto getById(Integer id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + id));
    }

    @Override
    @Transactional
    public DocumentDto upload(
            String fileName, String mimeType, byte[] content, Integer candidateId, Integer applicationId) {
        if (fileName == null || fileName.isBlank() || content == null || content.length == 0) {
            throw new IllegalArgumentException("A file name, MIME type, and non-empty file are required");
        }
        String detectedMimeType = mimeType == null || mimeType.isBlank()
                ? MediaTypeFactory.getMediaType(fileName).map(Object::toString).orElse("application/octet-stream")
                : mimeType;
        Document document = new Document();
        document.setType(documentType(fileName));
        document.setOriginalFileName(fileName);
        document.setDetectedMimeType(detectedMimeType);
        document.setSizeBytes(content.length);
        document.setContentHash(sha256(content));
        document.setContent(content.clone());
        document.setStatus(DocumentStatus.UPLOADED);
        document.setCreatedAt(Instant.now());
        if (candidateId != null) {
            document.setCandidate(candidateRepository.findById(candidateId)
                    .orElseThrow(() -> new EntityNotFoundException("Candidate not found: " + candidateId)));
        }
        if (applicationId != null) {
            document.setApplication(applicationRepository.findById(applicationId)
                    .orElseThrow(() -> new EntityNotFoundException("Application not found: " + applicationId)));
        }
        return toDto(repository.save(document));
    }

    @Override
    public DocumentDownloadDto download(Integer id) {
        Document document = getDocument(id);
        if (document.getStatus() != DocumentStatus.ACCEPTED
                && document.getStatus() != DocumentStatus.STORED
                && document.getStatus() != DocumentStatus.PROCESSED) {
            throw new IllegalStateException("Document is not available for download until it passes security scanning");
        }
        if (document.getContent() == null) {
            throw new EntityNotFoundException("Document content is unavailable: " + id);
        }
        return new DocumentDownloadDto(
                document.getOriginalFileName(),
                document.getDetectedMimeType(),
                document.getContent().clone());
    }

    @Override
    @Transactional
    public DocumentDto completeUpload(Integer id) {
        Document document = getDocument(id);
        if (document.getStatus() != DocumentStatus.UPLOADED) {
            throw new IllegalStateException("Only uploaded documents can be completed: " + id);
        }
        document.setStatus(DocumentStatus.VALIDATING);
        return toDto(repository.save(document));
    }

    @Override
    @Transactional
    public DocumentDto retryScan(Integer id) {
        Document document = getDocument(id);
        if (document.getStatus() != DocumentStatus.REJECTED_SECURITY_SCAN
                && document.getStatus() != DocumentStatus.PROCESSING_FAILED) {
            throw new IllegalStateException("Only documents with a failed scan can be retried: " + id);
        }
        document.setStatus(DocumentStatus.SCANNING);
        document.setFailureCode(null);
        document.setScannedAt(null);
        return toDto(repository.save(document));
    }

    @Override
    @Transactional
    public DocumentDto receiveScanResult(Integer id, SecurityScanResultDto result) {
        Document document = getDocument(id);
        if (document.getStatus() != DocumentStatus.SCANNING
                && document.getStatus() != DocumentStatus.VALIDATING) {
            throw new IllegalStateException("Document is not awaiting a security scan result: " + id);
        }
        document.setScanProvider(result.provider());
        document.setScannedAt(Instant.now());
        document.setStatus(result.accepted() ? DocumentStatus.ACCEPTED : DocumentStatus.REJECTED_SECURITY_SCAN);
        document.setFailureCode(result.accepted() ? null : result.failureCode());
        return toDto(repository.save(document));
    }

    @Override
    public DocumentDto save(DocumentDto dto) {
        Document document = new Document();
        document.setType(DocumentType.PDF);
        document.setOriginalFileName(dto.originalFileName());
        document.setDetectedMimeType(dto.detectedMimeType());
        document.setSizeBytes(0);
        document.setContentHash("pending");
        document.setStatus(DocumentStatus.UPLOADED);
        document.setCreatedAt(Instant.now());
        return toDto(repository.save(document));
    }

    @Override
    public DocumentDto update(Integer id, DocumentDto dto) {
        Document document = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + id));
        document.setOriginalFileName(dto.originalFileName());
        document.setDetectedMimeType(dto.detectedMimeType());
        document.setStatus(DocumentStatus.valueOf(dto.status()));
        return toDto(repository.save(document));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Document not found: " + id);
        }
        repository.deleteById(id);
    }

    private DocumentDto toDto(Document document) {
        return new DocumentDto(document.getId(), document.getOriginalFileName(),
                document.getDetectedMimeType(), document.getStatus().name());
    }

    private Document getDocument(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + id));
    }

    private DocumentType documentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toUpperCase(Locale.ROOT);
        try {
            return DocumentType.valueOf(extension);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unsupported document file type: " + extension, exception);
        }
    }

    private String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
