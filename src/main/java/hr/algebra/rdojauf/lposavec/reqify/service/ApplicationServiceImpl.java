package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationNoteDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationPermissionsDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationTimelineEventDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionOptionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.model.AllowedStageTransition;
import hr.algebra.rdojauf.lposavec.reqify.model.ApplicationNote;
import hr.algebra.rdojauf.lposavec.reqify.model.StageTransition;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationNoteRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.StageTransitionRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.CandidateRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyStageRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.ApplicationStatus;
import hr.algebra.rdojauf.lposavec.reqify.enums.ReviewStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.Application;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationReviewRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository repository;
    private final CandidateRepository candidateRepository;
    private final VacancyRepository vacancyRepository;
    private final VacancyStageRepository vacancyStageRepository;
    private final ApplicationNoteRepository noteRepository;
    private final StageTransitionRepository stageTransitionRepository;
    private final ApplicationReviewRepository reviewRepository;

    public ApplicationServiceImpl(
            ApplicationRepository repository,
            CandidateRepository candidateRepository,
            VacancyRepository vacancyRepository,
            VacancyStageRepository vacancyStageRepository,
            ApplicationNoteRepository noteRepository,
            StageTransitionRepository stageTransitionRepository,
            ApplicationReviewRepository reviewRepository) {
        this.repository = repository;
        this.candidateRepository = candidateRepository;
        this.vacancyRepository = vacancyRepository;
        this.vacancyStageRepository = vacancyStageRepository;
        this.noteRepository = noteRepository;
        this.stageTransitionRepository = stageTransitionRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    public List<ApplicationDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ApplicationDto> getByCandidateId(Integer candidateId) {
        if (!candidateRepository.existsById(candidateId)) {
            throw new EntityNotFoundException("Candidate not found: " + candidateId);
        }
        return repository.findAllByCandidate_Id(candidateId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ApplicationDto getById(Integer id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
    }

    @Override
    @Transactional
    public ApplicationDto withdraw(Integer id) {
        Application application = getApplication(id);
        if (application.getStatus() != ApplicationStatus.ACTIVE) {
            throw new IllegalStateException("Only active applications can be withdrawn: " + id);
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setWithdrawnAt(Instant.now());
        return toDto(repository.save(application));
    }

    @Override
    @Transactional
    public ApplicationDto reopen(Integer id) {
        Application application = getApplication(id);
        if (application.getStatus() != ApplicationStatus.WITHDRAWN
                && application.getStatus() != ApplicationStatus.CLOSED) {
            throw new IllegalStateException("Only withdrawn or closed applications can be reopened: " + id);
        }
        application.setStatus(ApplicationStatus.ACTIVE);
        application.setWithdrawnAt(null);
        application.setClosedAt(null);
        return toDto(repository.save(application));
    }

    @Override
    public List<StageTransitionOptionDto> getAvailableTransitions(Integer id) {
        Application application = getApplication(id);
        return application.getCurrentStage().getAllowedTransitions().stream()
                .map(transition -> new StageTransitionOptionDto(
                        transition.getId(),
                        transition.getTargetStage().getId(),
                        transition.getTargetStage().getKey(),
                        transition.getPermittedRoles().stream().map(Enum::name)
                                .collect(java.util.stream.Collectors.toUnmodifiableSet()),
                        transition.isCommentRequired(),
                        transition.isReviewRequired()))
                .toList();
    }

    @Override
    @Transactional
    public ApplicationDto transition(Integer id, StageTransitionRequestDto request) {
        Application application = getApplication(id);
        if (application.getStatus() != ApplicationStatus.ACTIVE) {
            throw new IllegalStateException("Only active applications can change stage: " + id);
        }
        if (request.targetStageId() == null) {
            throw new IllegalArgumentException("Target stage ID is required");
        }
        AllowedStageTransition allowed = application.getCurrentStage().getAllowedTransitions().stream()
                .filter(transition -> transition.getTargetStage().getId().equals(request.targetStageId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transition to stage " + request.targetStageId() + " is not allowed"));
        if (!allowed.getPermittedRoles().isEmpty()) {
            throw new IllegalStateException(
                    "This transition is role-restricted, but authenticated user roles are not available");
        }
        if (allowed.isCommentRequired() && (request.comment() == null || request.comment().isBlank())) {
            throw new IllegalArgumentException("A comment is required for this stage transition");
        }
        if (allowed.isReviewRequired()
                && !reviewRepository.existsByApplication_IdAndStatus(id, ReviewStatus.COMPLETED)) {
            throw new IllegalStateException("A completed review is required for this stage transition");
        }
        StageTransition history = new StageTransition();
        history.setApplication(application);
        history.setPreviousStage(application.getCurrentStage());
        history.setNewStage(allowed.getTargetStage());
        history.setComment(request.comment());
        history.setCreatedAt(Instant.now());
        stageTransitionRepository.save(history);
        application.setCurrentStage(allowed.getTargetStage());
        return toDto(repository.save(application));
    }

    @Override
    public StageTransitionDto getTransition(Integer applicationId, Integer transitionId) {
        return stageTransitionRepository.findByIdAndApplication_Id(transitionId, applicationId)
                .map(this::toStageTransitionDto)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transition not found for application: " + applicationId + ", transition: " + transitionId));
    }

    @Override
    public List<ApplicationNoteDto> getNotes(Integer applicationId) {
        getApplication(applicationId);
        return noteRepository.findAllByApplication_IdOrderByCreatedAtAsc(applicationId).stream()
                .map(this::toNoteDto)
                .toList();
    }

    @Override
    @Transactional
    public ApplicationNoteDto addNote(Integer applicationId, ApplicationNoteDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Note request is required");
        }
        ApplicationNote note = new ApplicationNote();
        note.setApplication(getApplication(applicationId));
        note.setContent(requireNoteContent(dto.content()));
        note.setCreatedAt(Instant.now());
        return toNoteDto(noteRepository.save(note));
    }

    @Override
    @Transactional
    public ApplicationNoteDto updateNote(Integer applicationId, Integer noteId, ApplicationNoteDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Note request is required");
        }
        ApplicationNote note = noteRepository.findById(noteId)
                .filter(existing -> existing.getApplication().getId().equals(applicationId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Application note not found: " + noteId + " for application: " + applicationId));
        note.setContent(requireNoteContent(dto.content()));
        return toNoteDto(noteRepository.save(note));
    }

    @Override
    @Transactional
    public void deleteNote(Integer applicationId, Integer noteId) {
        ApplicationNote note = noteRepository.findById(noteId)
                .filter(existing -> existing.getApplication().getId().equals(applicationId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Application note not found: " + noteId + " for application: " + applicationId));
        noteRepository.delete(note);
    }

    @Override
    public Map<String, String> getAnswers(Integer applicationId) {
        return Map.copyOf(getApplication(applicationId).getAnswers());
    }

    @Override
    @Transactional
    public Map<String, String> replaceAnswers(Integer applicationId, Map<String, String> answers) {
        if (answers == null || answers.entrySet().stream()
                .anyMatch(entry -> entry.getKey() == null || entry.getValue() == null)) {
            throw new IllegalArgumentException("Answer keys and values must not be null");
        }
        Application application = getApplication(applicationId);
        application.getAnswers().clear();
        application.getAnswers().putAll(Map.copyOf(answers));
        repository.save(application);
        return Map.copyOf(application.getAnswers());
    }

    @Override
    public List<ApplicationTimelineEventDto> getTimeline(Integer applicationId) {
        Application application = getApplication(applicationId);
        List<ApplicationTimelineEventDto> events = new java.util.ArrayList<>();
        events.add(new ApplicationTimelineEventDto(
                application.getCreatedAt(), "CREATED", "Application created"));
        stageTransitionRepository.findAllByApplication_IdOrderByCreatedAtAsc(applicationId).stream()
                .map(this::toStageTransitionDto)
                .forEach(transition -> events.add(new ApplicationTimelineEventDto(
                        transition.createdAt(),
                        "STAGE_CHANGED",
                        "Application moved from stage " + transition.previousStageId()
                                + " to stage " + transition.newStageId())));
        if (application.getWithdrawnAt() != null) {
            events.add(new ApplicationTimelineEventDto(
                    application.getWithdrawnAt(), "WITHDRAWN", "Application withdrawn"));
        }
        if (application.getClosedAt() != null) {
            events.add(new ApplicationTimelineEventDto(
                    application.getClosedAt(), "CLOSED", "Application closed"));
        }
        events.sort(java.util.Comparator.comparing(
                ApplicationTimelineEventDto::timestamp,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        return List.copyOf(events);
    }

    @Override
    public ApplicationPermissionsDto getPermissions(Integer applicationId) {
        ApplicationStatus status = getApplication(applicationId).getStatus();
        boolean active = status == ApplicationStatus.ACTIVE;
        boolean reopenable = status == ApplicationStatus.WITHDRAWN || status == ApplicationStatus.CLOSED;
        return new ApplicationPermissionsDto(active, reopenable, active, active);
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

    private Application getApplication(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
    }

    private ApplicationNoteDto toNoteDto(ApplicationNote note) {
        return new ApplicationNoteDto(
                note.getId(),
                note.getApplication().getId(),
                note.getContent(),
                note.getCreatedAt());
    }

    private StageTransitionDto toStageTransitionDto(StageTransition transition) {
        return new StageTransitionDto(
                transition.getId(),
                transition.getApplication().getId(),
                transition.getPreviousStage().getId(),
                transition.getNewStage().getId(),
                transition.getActorUserId(),
                transition.getActorRole() == null ? null : transition.getActorRole().name(),
                transition.getComment(),
                transition.getCreatedAt());
    }

    private String requireNoteContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Note content must not be blank");
        }
        return content;
    }
}
