package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ExportDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExportRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ExportService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/exports")
public class ExportController {
    private final ExportService service;

    public ExportController(ExportService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ExportDto> create(@RequestBody ExportRequestDto body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(body));
    }

    @GetMapping
    public ResponseEntity<List<ExportDto>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{exportId}/status")
    public ResponseEntity<ExportDto> status(@PathVariable Integer exportId) {
        return ResponseEntity.ok(service.getById(exportId));
    }

    @GetMapping("/{exportId}/download")
    public ResponseEntity<ByteArrayResource> download(@PathVariable Integer exportId) {
        ExportService.ExportContent export = service.download(exportId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(export.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''"
                                + java.net.URLEncoder.encode(export.fileName(), StandardCharsets.UTF_8)
                                        .replace("+", "%20"))
                .body(new ByteArrayResource(export.content()));
    }
}
