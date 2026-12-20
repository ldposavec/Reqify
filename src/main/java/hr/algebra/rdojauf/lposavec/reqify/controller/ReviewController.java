package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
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
    public List<ApiResourceDto> templates() {
        return List.of();
    }

    @PostMapping("/review-templates")
    public ApiResourceDto createTemplate(@RequestBody ApiResourceDto body) {
        return new ApiResourceDto(null, "Review template created");
    }

    @PatchMapping("/review-templates/{templateId}")
    public ApiResourceDto patchTemplate(@PathVariable Integer templateId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(templateId, "Review template updated");
    }

    @PostMapping("/review-templates/{templateId}/publish")
    public ApiResourceDto publishTemplate(@PathVariable Integer templateId) {
        return new ApiResourceDto(templateId, "Review template published");
    }
}
