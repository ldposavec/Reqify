package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.DocumentRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.DocumentStatus;
import hr.algebra.rdojauf.lposavec.reqify.enums.DocumentType;
import hr.algebra.rdojauf.lposavec.reqify.model.Document;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;

    public DocumentServiceImpl(DocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<DocumentDto> getAll() {
        return repository.findAll().stream()
                .map(document -> new DocumentDto(document.getId(), document.getOriginalFileName(),
                        document.getDetectedMimeType(), document.getStatus().name()))
                .toList();
    }

    @Override
    public DocumentDto getById(Integer id) {
        return repository.findById(id)
                .map(document -> new DocumentDto(document.getId(), document.getOriginalFileName(),
                        document.getDetectedMimeType(), document.getStatus().name()))
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + id));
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
}
