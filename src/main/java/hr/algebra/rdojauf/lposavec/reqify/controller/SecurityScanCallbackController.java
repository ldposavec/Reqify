package hr.algebra.rdojauf.lposavec.reqify.controller;

import org.springframework.http.ResponseEntity;
import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SecurityScanResultDto;
import hr.algebra.rdojauf.lposavec.reqify.service.DocumentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/security-scans")
public class SecurityScanCallbackController {
    private final DocumentService documentService;

    public SecurityScanCallbackController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/{scanId}/result")
    public ResponseEntity<DocumentDto> receive(
            @PathVariable Integer scanId,
            @RequestBody SecurityScanResultDto result) {
        return ResponseEntity.ok(documentService.receiveScanResult(scanId, result));
    }
}
