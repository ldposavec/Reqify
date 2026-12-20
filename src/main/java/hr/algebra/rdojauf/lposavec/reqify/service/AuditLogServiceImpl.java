package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.AuditLogDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.AuditLogRepository;
import hr.algebra.rdojauf.lposavec.reqify.model.AuditLog;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class AuditLogServiceImpl implements AuditLogService {
    private final AuditLogRepository repository;

    public AuditLogServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AuditLogDto> getAll() {
        return repository.findAll().stream().map(log -> new AuditLogDto(
                log.getId(),
                log.getAction(),
                log.getActorUserId(),
                log.getResourceType(),
                log.getResourceId(),
                log.getCreatedAt())).toList();
    }

    @Override
    public AuditLogDto getById(Integer id) {
        return repository.findById(id).map(log -> new AuditLogDto(
                        log.getId(),
                        log.getAction(),
                        log.getActorUserId(),
                        log.getResourceType(),
                        log.getResourceId(),
                        log.getCreatedAt()))
                .orElseThrow(() -> new EntityNotFoundException("Audit log not found: " + id));
    }

    @Override
    public AuditLogDto save(AuditLogDto dto) {
        AuditLog log = new AuditLog();
        log.setAction(dto.action());
        log.setActorUserId(dto.actorUserId());
        log.setResourceType(dto.resourceType());
        log.setResourceId(dto.resourceId());
        log.setCreatedAt(dto.createdAt() == null ? Instant.now() : dto.createdAt());
        return toDto(repository.save(log));
    }

    @Override
    public AuditLogDto update(Integer id, AuditLogDto dto) {
        AuditLog log = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit log not found: " + id));
        log.setAction(dto.action());
        log.setActorUserId(dto.actorUserId());
        log.setResourceType(dto.resourceType());
        log.setResourceId(dto.resourceId());
        return toDto(repository.save(log));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Audit log not found: " + id);
        }
        repository.deleteById(id);
    }

    private AuditLogDto toDto(AuditLog log) {
        return new AuditLogDto(log.getId(), log.getAction(), log.getActorUserId(),
                log.getResourceType(), log.getResourceId(), log.getCreatedAt());
    }
}
