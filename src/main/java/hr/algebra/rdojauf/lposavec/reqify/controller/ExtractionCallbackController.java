package hr.algebra.rdojauf.lposavec.reqify.controller;

import org.springframework.http.HttpStatus;
import hr.algebra.rdojauf.lposavec.reqify.dto.CvExtractionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExtractionCallbackDto;
import hr.algebra.rdojauf.lposavec.reqify.service.CvExtractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/extractions")
public class ExtractionCallbackController {
    private final CvExtractionService service;

    public ExtractionCallbackController(CvExtractionService service) {
        this.service = service;
    }

    @PostMapping("/{jobId}/completed")
    public ResponseEntity<CvExtractionDto> completed(
            @PathVariable Integer jobId,
            @RequestBody ExtractionCallbackDto callback) {
        return ResponseEntity.ok(service.complete(jobId, callback));
    }

    @PostMapping("/{jobId}/failed")
    public ResponseEntity<CvExtractionDto> failed(
            @PathVariable Integer jobId,
            @RequestBody ExtractionCallbackDto callback) {
        return ResponseEntity.ok(service.fail(jobId, callback));
    }
}
