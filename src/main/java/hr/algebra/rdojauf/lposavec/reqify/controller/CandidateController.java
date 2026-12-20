package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.CandidateDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.service.ApplicationService;
import hr.algebra.rdojauf.lposavec.reqify.service.CandidateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidates")
public class CandidateController {
    private final CandidateService service;
    private final ApplicationService applicationService;

    public CandidateController(CandidateService service, ApplicationService applicationService) {
        this.service = service;
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<CandidateDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CandidateDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidateDto create(@RequestBody CandidateDto body) {
        return service.save(body);
    }

    @PatchMapping("/{id}")
    public CandidateDto update(@PathVariable Integer id, @RequestBody CandidateDto body) {
        body.setId(id);
        return service.update(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @PutMapping("/{candidateId}/skills")
    public CandidateDto skills(@PathVariable Integer candidateId, @RequestBody CandidateDto body) {
        body.setId(candidateId);
        return service.update(body);
    }

    @PutMapping("/{candidateId}/education")
    public CandidateDto education(@PathVariable Integer candidateId, @RequestBody CandidateDto body) {
        body.setId(candidateId);
        return service.update(body);
    }

    @PutMapping("/{candidateId}/experience")
    public CandidateDto experience(@PathVariable Integer candidateId, @RequestBody CandidateDto body) {
        body.setId(candidateId);
        return service.update(body);
    }

    @PutMapping("/{candidateId}/certifications")
    public CandidateDto certifications(@PathVariable Integer candidateId, @RequestBody CandidateDto body) {
        body.setId(candidateId);
        return service.update(body);
    }

    @GetMapping("/{candidateId}/applications")
    public ResponseEntity<List<ApplicationDto>> applications(@PathVariable Integer candidateId) {
        return ResponseEntity.ok(applicationService.getByCandidateId(candidateId));
    }
}
