package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;

import java.util.List;

public interface DocumentService {
    List<DocumentDto> getAll();
    DocumentDto getById(Integer id);
    DocumentDto save(DocumentDto dto);
    DocumentDto update(Integer id, DocumentDto dto);
    void deleteById(Integer id);
}
