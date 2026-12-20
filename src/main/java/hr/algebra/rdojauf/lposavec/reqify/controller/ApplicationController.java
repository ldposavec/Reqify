package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationNoteDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationPermissionsDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationTimelineEventDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.CvExtractionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExtractionUpdateRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.DocumentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionOptionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ApplicationService;
import hr.algebra.rdojauf.lposavec.reqify.service.DocumentService;
import hr.algebra.rdojauf.lposavec.reqify.service.CvExtractionService;
import hr.algebra.rdojauf.lposavec.reqify.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/applications")
public class ApplicationController {
    private final ApplicationService service;
    private final ReviewService reviewService;
    private final DocumentService documentService;
    private final CvExtractionService extractionService;

    public ApplicationController(
            ApplicationService service,
            ReviewService reviewService,
            DocumentService documentService,
            CvExtractionService extractionService) {
        this.service = service;
        this.reviewService = reviewService;
        this.documentService = documentService;
        this.extractionService = extractionService;
    }

    @GetMapping
    public List<ApplicationDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ApplicationDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDto create(@RequestBody ApplicationDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public ApplicationDto update(@PathVariable Integer id, @RequestBody ApplicationDto dto) {
        return service.update(id, dto);
    }

    @PatchMapping("/{id}")
    public ApplicationDto patch(@PathVariable Integer id, @RequestBody ApplicationDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @PostMapping("/{applicationId}/withdraw")
    public ResponseEntity<ApplicationDto> withdraw(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.withdraw(applicationId));
    }

    @PostMapping("/{applicationId}/reopen")
    public ResponseEntity<ApplicationDto> reopen(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.reopen(applicationId));
    }

    @GetMapping("/{applicationId}/available-transitions")
    public ResponseEntity<List<StageTransitionOptionDto>> availableTransitions(
            @PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.getAvailableTransitions(applicationId));
    }

    @PostMapping("/{applicationId}/transitions")
    public ResponseEntity<ApplicationDto> transition(
            @PathVariable Integer applicationId,
            @RequestBody StageTransitionRequestDto request) {
        return ResponseEntity.ok(service.transition(applicationId, request));
    }

    @GetMapping("/{applicationId}/transitions/{transitionId}")
    public ResponseEntity<StageTransitionDto> transition(
            @PathVariable Integer applicationId,
            @PathVariable Integer transitionId) {
        return ResponseEntity.ok(service.getTransition(applicationId, transitionId));
    }

    @GetMapping("/{applicationId}/notes")
    public ResponseEntity<List<ApplicationNoteDto>> notes(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.getNotes(applicationId));
    }

    @PostMapping("/{applicationId}/notes")
    public ResponseEntity<ApplicationNoteDto> addNote(
            @PathVariable Integer applicationId,
            @RequestBody ApplicationNoteDto note) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addNote(applicationId, note));
    }

    @PatchMapping("/{applicationId}/notes/{noteId}")
    public ResponseEntity<ApplicationNoteDto> patchNote(
            @PathVariable Integer applicationId,
            @PathVariable Integer noteId,
            @RequestBody ApplicationNoteDto note) {
        return ResponseEntity.ok(service.updateNote(applicationId, noteId, note));
    }

    @DeleteMapping("/{applicationId}/notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable Integer applicationId, @PathVariable Integer noteId) {
        service.deleteNote(applicationId, noteId);
    }

    @GetMapping("/{applicationId}/answers")
    public ResponseEntity<Map<String, String>> answers(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.getAnswers(applicationId));
    }

    @PutMapping("/{applicationId}/answers")
    public ResponseEntity<Map<String, String>> replaceAnswers(
            @PathVariable Integer applicationId,
            @RequestBody Map<String, String> answers) {
        return ResponseEntity.ok(service.replaceAnswers(applicationId, answers));
    }

    @GetMapping("/{applicationId}/reviews")
    public ResponseEntity<List<ReviewDto>> reviews(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(reviewService.getByApplicationId(applicationId));
    }

    @PostMapping("/{applicationId}/reviews")
    public ResponseEntity<ReviewDto> addReview(
            @PathVariable Integer applicationId,
            @RequestBody ReviewDto review) {
        service.getById(applicationId);
        if (!applicationId.equals(review.applicationId())) {
            throw new IllegalArgumentException("Review applicationId must match the request path");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.save(review));
    }

    @GetMapping("/{applicationId}/reviews/{reviewId}")
    public ResponseEntity<ReviewDto> review(
            @PathVariable Integer applicationId,
            @PathVariable Integer reviewId) {
        return ResponseEntity.ok(reviewService.getByApplicationIdAndId(applicationId, reviewId));
    }

    @GetMapping("/{applicationId}/extraction")
    public ResponseEntity<CvExtractionDto> extraction(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(extractionService.getByApplicationId(applicationId));
    }

    @PatchMapping("/{applicationId}/extraction")
    public ResponseEntity<CvExtractionDto> patchExtraction(
            @PathVariable Integer applicationId,
            @RequestBody ExtractionUpdateRequestDto extraction) {
        return ResponseEntity.ok(extractionService.update(applicationId, extraction.structuredPayload()));
    }

    @PostMapping("/{applicationId}/extraction/confirm")
    public ResponseEntity<CvExtractionDto> confirmExtraction(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(extractionService.confirm(applicationId));
    }

    @PostMapping("/{applicationId}/extraction/retry")
    public ResponseEntity<CvExtractionDto> retryExtraction(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(extractionService.retry(applicationId));
    }

    @GetMapping("/{applicationId}/documents")
    public ResponseEntity<List<DocumentDto>> documents(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(documentService.getByApplicationId(applicationId));
    }

    @GetMapping("/{applicationId}/timeline")
    public ResponseEntity<List<ApplicationTimelineEventDto>> timeline(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.getTimeline(applicationId));
    }

    @GetMapping("/{applicationId}/permissions")
    public ResponseEntity<ApplicationPermissionsDto> permissions(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(service.getPermissions(applicationId));
    }
}
