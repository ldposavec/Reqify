package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDownloadDto;
import hr.algebra.rdojauf.lposavec.reqify.service.DocumentService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/documents")
public class DocumentController {
    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @GetMapping
    public List<DocumentDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DocumentDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto create(@RequestBody DocumentDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public DocumentDto update(@PathVariable Integer id, @RequestBody DocumentDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @GetMapping("/{documentId}/status")
    public ResponseEntity<DocumentDto> status(@PathVariable Integer documentId) {
        return ResponseEntity.ok(service.getById(documentId));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<ByteArrayResource> download(@PathVariable Integer documentId) {
        DocumentDownloadDto download = service.download(documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''"
                                + java.net.URLEncoder.encode(download.fileName(), StandardCharsets.UTF_8)
                                        .replace("+", "%20"))
                .body(new ByteArrayResource(download.content()));
    }

    @PostMapping("/upload")
    public ResponseEntity<DocumentDto> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Integer candidateId,
            @RequestParam(required = false) Integer applicationId) throws IOException {
        DocumentDto document = service.upload(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes(),
                candidateId,
                applicationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @GetMapping("/upload/{uploadId}")
    public ResponseEntity<DocumentDto> uploadStatus(@PathVariable Integer uploadId) {
        return ResponseEntity.ok(service.getById(uploadId));
    }

    @PostMapping("/upload/{uploadId}/complete")
    public ResponseEntity<DocumentDto> completeUpload(@PathVariable Integer uploadId) {
        return ResponseEntity.ok(service.completeUpload(uploadId));
    }

    @PostMapping("/{documentId}/scan/retry")
    public ResponseEntity<DocumentDto> retryScan(@PathVariable Integer documentId) {
        return ResponseEntity.ok(service.retryScan(documentId));
    }
}
