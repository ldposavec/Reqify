package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDownloadDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SecurityScanResultDto;

import java.util.List;

public interface DocumentService {
    List<DocumentDto> getAll();
    List<DocumentDto> getByApplicationId(Integer applicationId);
    DocumentDto getById(Integer id);
    DocumentDto upload(String fileName, String mimeType, byte[] content,
            Integer candidateId, Integer applicationId);
    DocumentDownloadDto download(Integer id);
    DocumentDto completeUpload(Integer id);
    DocumentDto retryScan(Integer id);
    DocumentDto receiveScanResult(Integer id, SecurityScanResultDto result);
    DocumentDto save(DocumentDto dto);
    DocumentDto update(Integer id, DocumentDto dto);
    void deleteById(Integer id);
}
