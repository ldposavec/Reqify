package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
public class ApplicationController {
    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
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
    public ApiResourceDto withdraw(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Application withdrawn");
    }

    @PostMapping("/{applicationId}/reopen")
    public ApiResourceDto reopen(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Application reopened");
    }

    @GetMapping("/{applicationId}/available-transitions")
    public List<ApiResourceDto> availableTransitions(@PathVariable Integer applicationId) {
        return List.of();
    }

    @PostMapping("/{applicationId}/transitions")
    public ApiResourceDto transition(@PathVariable Integer applicationId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(applicationId, "Application transitioned");
    }

    @GetMapping("/{applicationId}/transitions/{transitionId}")
    public ApiResourceDto transition(@PathVariable Integer applicationId, @PathVariable Integer transitionId) {
        return new ApiResourceDto(transitionId, "Application transition");
    }

    @GetMapping("/{applicationId}/notes")
    public List<ApiResourceDto> notes(@PathVariable Integer applicationId) {
        return List.of();
    }

    @PostMapping("/{applicationId}/notes")
    public ApiResourceDto addNote(@PathVariable Integer applicationId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(applicationId, "Note created");
    }

    @PatchMapping("/{applicationId}/notes/{noteId}")
    public ApiResourceDto patchNote(@PathVariable Integer applicationId, @PathVariable Integer noteId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(noteId, "Note updated");
    }

    @DeleteMapping("/{applicationId}/notes/{noteId}")
    public void deleteNote(@PathVariable Integer applicationId, @PathVariable Integer noteId) {
    }

    @GetMapping("/{applicationId}/answers")
    public ApiResourceDto answers(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Application answers");
    }

    @PutMapping("/{applicationId}/answers")
    public ApiResourceDto replaceAnswers(@PathVariable Integer applicationId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(applicationId, "Application answers updated");
    }

    @GetMapping("/{applicationId}/reviews")
    public List<ApiResourceDto> reviews(@PathVariable Integer applicationId) {
        return List.of();
    }

    @PostMapping("/{applicationId}/reviews")
    public ApiResourceDto addReview(@PathVariable Integer applicationId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(applicationId, "Review created");
    }

    @GetMapping("/{applicationId}/reviews/{reviewId}")
    public ApiResourceDto review(@PathVariable Integer applicationId, @PathVariable Integer reviewId) {
        return new ApiResourceDto(reviewId, "Review");
    }

    @GetMapping("/{applicationId}/extraction")
    public ApiResourceDto extraction(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Extraction");
    }

    @PatchMapping("/{applicationId}/extraction")
    public ApiResourceDto patchExtraction(@PathVariable Integer applicationId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(applicationId, "Extraction updated");
    }

    @PostMapping("/{applicationId}/extraction/confirm")
    public ApiResourceDto confirmExtraction(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Extraction confirmed");
    }

    @PostMapping("/{applicationId}/extraction/retry")
    public ApiResourceDto retryExtraction(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Extraction retry requested");
    }

    @GetMapping("/{applicationId}/documents")
    public List<ApiResourceDto> documents(@PathVariable Integer applicationId) {
        return List.of();
    }

    @GetMapping("/{applicationId}/timeline")
    public List<ApiResourceDto> timeline(@PathVariable Integer applicationId) {
        return List.of();
    }

    @GetMapping("/{applicationId}/permissions")
    public ApiResourceDto permissions(@PathVariable Integer applicationId) {
        return new ApiResourceDto(applicationId, "Application permissions");
    }
}
