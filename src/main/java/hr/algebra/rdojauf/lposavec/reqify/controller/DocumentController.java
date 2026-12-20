package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import hr.algebra.rdojauf.lposavec.reqify.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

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
    public ApiResourceDto status(@PathVariable Integer documentId) {
        return new ApiResourceDto(documentId, service.getById(documentId).status());
    }

    @GetMapping("/{documentId}/download")
    public ApiResourceDto download(@PathVariable Integer documentId) {
        return new ApiResourceDto(documentId, "Document " + service.getById(documentId).originalFileName());
    }

    @PostMapping("/upload")
    public ApiResourceDto upload(@RequestBody ApiResourceDto body) {
        return new ApiResourceDto(null, "Document upload");
    }

    @GetMapping("/upload/{uploadId}")
    public ApiResourceDto uploadStatus(@PathVariable Integer uploadId) {
        return new ApiResourceDto(uploadId, "Upload");
    }

    @PostMapping("/upload/{uploadId}/complete")
    public ApiResourceDto completeUpload(@PathVariable Integer uploadId) {
        return new ApiResourceDto(uploadId, "Upload completed");
    }

    @PostMapping("/{documentId}/scan/retry")
    public ApiResourceDto retryScan(@PathVariable Integer documentId) {
        return new ApiResourceDto(documentId, "Document scan retry requested");
    }
}
