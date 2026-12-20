package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.CandidateRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyStageRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.ApplicationStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.Application;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository repository;
    private final CandidateRepository candidateRepository;
    private final VacancyRepository vacancyRepository;
    private final VacancyStageRepository vacancyStageRepository;

    public ApplicationServiceImpl(
            ApplicationRepository repository,
            CandidateRepository candidateRepository,
            VacancyRepository vacancyRepository,
            VacancyStageRepository vacancyStageRepository) {
        this.repository = repository;
        this.candidateRepository = candidateRepository;
        this.vacancyRepository = vacancyRepository;
        this.vacancyStageRepository = vacancyStageRepository;
    }

    @Override
    public List<ApplicationDto> getAll() {
        return repository.findAll().stream()
                .map(application -> new ApplicationDto(
                        application.getId(),
                        application.getReference(),
                        application.getCandidate().getId(),
                        application.getVacancy().getId(),
                        application.getCurrentStage().getId(),
                        application.getStatus().name()))
                .toList();
    }

    @Override
    public ApplicationDto getById(Integer id) {
        return repository.findById(id)
                .map(application -> new ApplicationDto(
                        application.getId(),
                        application.getReference(),
                        application.getCandidate().getId(),
                        application.getVacancy().getId(),
                        application.getCurrentStage().getId(),
                        application.getStatus().name()))
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
    }

    @Override
    public ApplicationDto save(ApplicationDto dto) {
        Application application = new Application();
        application.setReference(dto.reference());
        application.setCandidate(candidateRepository.findById(dto.candidateId())
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found: " + dto.candidateId())));
        application.setVacancy(vacancyRepository.findById(dto.vacancyId())
                .orElseThrow(() -> new EntityNotFoundException("Vacancy not found: " + dto.vacancyId())));
        application.setCurrentStage(vacancyStageRepository.findById(dto.currentStageId())
                .orElseThrow(() -> new EntityNotFoundException("Vacancy stage not found: " + dto.currentStageId())));
        application.setStatus(ApplicationStatus.valueOf(dto.status()));
        application.setCreatedAt(Instant.now());
        return toDto(repository.save(application));
    }

    @Override
    public ApplicationDto update(Integer id, ApplicationDto dto) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
        application.setReference(dto.reference());
        application.setStatus(ApplicationStatus.valueOf(dto.status()));
        return toDto(repository.save(application));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Application not found: " + id);
        }
        repository.deleteById(id);
    }

    private ApplicationDto toDto(Application application) {
        return new ApplicationDto(
                application.getId(),
                application.getReference(),
                application.getCandidate().getId(),
                application.getVacancy().getId(),
                application.getCurrentStage().getId(),
                application.getStatus().name());
    }
}
