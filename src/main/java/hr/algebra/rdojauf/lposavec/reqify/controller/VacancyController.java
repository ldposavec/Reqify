package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AuditLogDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyAssignmentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStatisticsDto;
import hr.algebra.rdojauf.lposavec.reqify.service.VacancyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
        return service.changeStatus(vacancyId, "OPEN");
    }

    @PostMapping("/{vacancyId}/pause")
    public VacancyDto pause(@PathVariable Integer vacancyId) {
        return service.changeStatus(vacancyId, "PAUSED");
    }

    @PostMapping("/{vacancyId}/close")
    public VacancyDto close(@PathVariable Integer vacancyId) {
        return service.changeStatus(vacancyId, "CLOSED");
    }

    @GetMapping("/{vacancyId}/stages")
    public ResponseEntity<List<VacancyStageDto>> stages(@PathVariable Integer vacancyId) {
        return ResponseEntity.ok(service.getStages(vacancyId));
    }

    @PostMapping("/{vacancyId}/stages")
    public ResponseEntity<VacancyStageDto> addStage(
            @PathVariable Integer vacancyId,
            @RequestBody VacancyStageRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStage(vacancyId, request));
    }

    @PatchMapping("/{vacancyId}/stages/{stageId}")
    public ResponseEntity<VacancyStageDto> patchStage(
            @PathVariable Integer vacancyId,
            @PathVariable Integer stageId,
            @RequestBody VacancyStageRequestDto request) {
        return ResponseEntity.ok(service.updateStage(vacancyId, stageId, request));
    }

    @DeleteMapping("/{vacancyId}/stages/{stageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStage(@PathVariable Integer vacancyId, @PathVariable Integer stageId) {
        service.deleteStage(vacancyId, stageId);
    }

    @PutMapping("/{vacancyId}/stages/order")
    public ResponseEntity<List<VacancyStageDto>> orderStages(
            @PathVariable Integer vacancyId,
            @RequestBody List<Integer> stageIds) {
        return ResponseEntity.ok(service.reorderStages(vacancyId, stageIds));
    }

    @GetMapping("/{vacancyId}/transitions")
    public ResponseEntity<List<AllowedStageTransitionDto>> transitions(@PathVariable Integer vacancyId) {
        return ResponseEntity.ok(service.getTransitions(vacancyId));
    }

    @PostMapping("/{vacancyId}/transitions")
    public ResponseEntity<AllowedStageTransitionDto> addTransition(
            @PathVariable Integer vacancyId,
            @RequestBody AllowedStageTransitionRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addTransition(vacancyId, request));
    }

    @PatchMapping("/{vacancyId}/transitions/{transitionId}")
    public ResponseEntity<AllowedStageTransitionDto> patchTransition(
            @PathVariable Integer vacancyId,
            @PathVariable Integer transitionId,
            @RequestBody AllowedStageTransitionRequestDto request) {
        return ResponseEntity.ok(service.updateTransition(vacancyId, transitionId, request));
    }

    @DeleteMapping("/{vacancyId}/transitions/{transitionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTransition(@PathVariable Integer vacancyId, @PathVariable Integer transitionId) {
        service.deleteTransition(vacancyId, transitionId);
    }

    @GetMapping("/{vacancyId}/assignments")
    public ResponseEntity<List<VacancyAssignmentDto>> assignments(@PathVariable Integer vacancyId) {
        return ResponseEntity.ok(service.getAssignments(vacancyId));
    }

    @PostMapping("/{vacancyId}/assignments")
    public ResponseEntity<VacancyAssignmentDto> addAssignment(
            @PathVariable Integer vacancyId,
            @RequestBody VacancyAssignmentDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addAssignment(vacancyId, request));
    }

    @DeleteMapping("/{vacancyId}/assignments/{assignmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssignment(@PathVariable Integer vacancyId, @PathVariable Integer assignmentId) {
        service.deleteAssignment(vacancyId, assignmentId);
    }

    @GetMapping("/{vacancyId}/statistics")
    public ResponseEntity<VacancyStatisticsDto> statistics(@PathVariable Integer vacancyId) {
        return ResponseEntity.ok(service.getStatistics(vacancyId));
    }

    @GetMapping("/{vacancyId}/activity")
    public ResponseEntity<List<AuditLogDto>> activity(@PathVariable Integer vacancyId) {
        return ResponseEntity.ok(service.getActivity(vacancyId));
    }
}
