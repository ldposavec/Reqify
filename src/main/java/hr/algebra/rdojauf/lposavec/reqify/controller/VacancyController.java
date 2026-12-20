package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import hr.algebra.rdojauf.lposavec.reqify.service.VacancyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vacancies")
public class VacancyController {
    private final VacancyService service;

    public VacancyController(VacancyService service) {
        this.service = service;
    }

    @GetMapping
    public List<VacancyDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public VacancyDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VacancyDto create(@RequestBody VacancyDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public VacancyDto update(@PathVariable Integer id, @RequestBody VacancyDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @PatchMapping("/{vacancyId}")
    public VacancyDto patch(@PathVariable Integer vacancyId, @RequestBody VacancyDto body) {
        return service.update(vacancyId, body);
    }

    @PostMapping("/{vacancyId}/publish")
    public VacancyDto publish(@PathVariable Integer vacancyId) {
        return service.getById(vacancyId);
    }

    @PostMapping("/{vacancyId}/pause")
    public VacancyDto pause(@PathVariable Integer vacancyId) {
        return service.getById(vacancyId);
    }

    @PostMapping("/{vacancyId}/close")
    public VacancyDto close(@PathVariable Integer vacancyId) {
        return service.getById(vacancyId);
    }

    @GetMapping("/{vacancyId}/stages")
    public List<ApiResourceDto> stages(@PathVariable Integer vacancyId) {
        return List.of();
    }

    @PostMapping("/{vacancyId}/stages")
    public ApiResourceDto addStage(@PathVariable Integer vacancyId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(vacancyId, "Stage created");
    }

    @PatchMapping("/{vacancyId}/stages/{stageId}")
    public ApiResourceDto patchStage(@PathVariable Integer vacancyId, @PathVariable Integer stageId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(stageId, "Stage updated");
    }

    @DeleteMapping("/{vacancyId}/stages/{stageId}")
    public void deleteStage(@PathVariable Integer vacancyId, @PathVariable Integer stageId) {
    }

    @PutMapping("/{vacancyId}/stages/order")
    public ApiResourceDto orderStages(@PathVariable Integer vacancyId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(vacancyId, "Stage order updated");
    }

    @GetMapping("/{vacancyId}/transitions")
    public List<ApiResourceDto> transitions(@PathVariable Integer vacancyId) {
        return List.of();
    }

    @PostMapping("/{vacancyId}/transitions")
    public ApiResourceDto addTransition(@PathVariable Integer vacancyId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(vacancyId, "Transition created");
    }

    @PatchMapping("/{vacancyId}/transitions/{transitionId}")
    public ApiResourceDto patchTransition(@PathVariable Integer vacancyId, @PathVariable Integer transitionId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(transitionId, "Transition updated");
    }

    @DeleteMapping("/{vacancyId}/transitions/{transitionId}")
    public void deleteTransition(@PathVariable Integer vacancyId, @PathVariable Integer transitionId) {
    }

    @GetMapping("/{vacancyId}/assignments")
    public List<ApiResourceDto> assignments(@PathVariable Integer vacancyId) {
        return List.of();
    }

    @PostMapping("/{vacancyId}/assignments")
    public ApiResourceDto addAssignment(@PathVariable Integer vacancyId, @RequestBody ApiResourceDto body) {
        return new ApiResourceDto(vacancyId, "Assignment created");
    }

    @DeleteMapping("/{vacancyId}/assignments/{assignmentId}")
    public void deleteAssignment(@PathVariable Integer vacancyId, @PathVariable Integer assignmentId) {
    }

    @GetMapping("/{vacancyId}/statistics")
    public ApiResourceDto statistics(@PathVariable Integer vacancyId) {
        return new ApiResourceDto(vacancyId, "Vacancy statistics");
    }

    @GetMapping("/{vacancyId}/activity")
    public List<ApiResourceDto> activity(@PathVariable Integer vacancyId) {
        return List.of();
    }
}
