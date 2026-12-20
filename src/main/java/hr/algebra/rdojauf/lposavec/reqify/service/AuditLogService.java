package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.AuditLogDto;

import java.util.List;

public interface AuditLogService {
    List<AuditLogDto> getAll();
    AuditLogDto getById(Integer id);
    AuditLogDto save(AuditLogDto dto);
    AuditLogDto update(Integer id, AuditLogDto dto);
    void deleteById(Integer id);
}
