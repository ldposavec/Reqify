package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewTemplateDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ReviewService;
import hr.algebra.rdojauf.lposavec.reqify.service.ReviewTemplateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    private final ReviewService service;
    private final ReviewTemplateService templateService;

    public ReviewController(ReviewService service, ReviewTemplateService templateService) {
        this.service = service;
        this.templateService = templateService;
    }

    @GetMapping
    public List<ReviewDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ReviewDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto create(@RequestBody ReviewDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public ReviewDto update(@PathVariable Integer id, @RequestBody ReviewDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @PatchMapping("/{reviewId}")
    public ReviewDto patch(@PathVariable Integer reviewId, @RequestBody ReviewDto body) {
        return service.update(reviewId, body);
    }

    @PostMapping("/{reviewId}/complete")
    public ReviewDto complete(@PathVariable Integer reviewId) {
        ReviewDto review = service.getById(reviewId);
        return service.update(reviewId, new ReviewDto(review.id(), review.applicationId(),
                review.type(), "COMPLETED", review.notes()));
    }

    @PostMapping("/{reviewId}/reopen")
    public ReviewDto reopen(@PathVariable Integer reviewId) {
        ReviewDto review = service.getById(reviewId);
        return service.update(reviewId, new ReviewDto(review.id(), review.applicationId(),
                review.type(), "NOT_STARTED", review.notes()));
    }

    @GetMapping("/review-templates")
    public ResponseEntity<List<ReviewTemplateDto>> templates() {
        return ResponseEntity.ok(templateService.getAll());
    }

    @PostMapping("/review-templates")
    public ResponseEntity<ReviewTemplateDto> createTemplate(@RequestBody ReviewTemplateDto body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(templateService.create(body));
    }

    @PatchMapping("/review-templates/{templateId}")
    public ResponseEntity<ReviewTemplateDto> patchTemplate(
            @PathVariable Integer templateId,
            @RequestBody ReviewTemplateDto body) {
        return ResponseEntity.ok(templateService.update(templateId, body));
    }

    @PostMapping("/review-templates/{templateId}/publish")
    public ResponseEntity<ReviewTemplateDto> publishTemplate(@PathVariable Integer templateId) {
        return ResponseEntity.ok(templateService.publish(templateId));
    }
}
