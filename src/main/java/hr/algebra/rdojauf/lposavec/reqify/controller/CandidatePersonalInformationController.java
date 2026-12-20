package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.CandidatePersonalInformationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import hr.algebra.rdojauf.lposavec.reqify.service.CandidatePersonalInformationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidate-personal-information")
public class CandidatePersonalInformationController {
    private final CandidatePersonalInformationService service;

    public CandidatePersonalInformationController(CandidatePersonalInformationService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidatePersonalInformationDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CandidatePersonalInformationDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatePersonalInformationDto create(
            @RequestBody CandidatePersonalInformationDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public CandidatePersonalInformationDto update(
            @PathVariable Integer id, @RequestBody CandidatePersonalInformationDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @GetMapping("/candidates/{candidateId}/personal-information")
    public CandidatePersonalInformationDto getForCandidate(@PathVariable Integer candidateId) {
        return service.getById(candidateId);
    }

    @PatchMapping("/candidates/{candidateId}/personal-information")
    public CandidatePersonalInformationDto patchForCandidate(
            @PathVariable Integer candidateId,
            @RequestBody CandidatePersonalInformationDto body) {
        return service.update(candidateId, body);
    }
}
