package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AuditLogDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyAssignmentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStatisticsDto;
import hr.algebra.rdojauf.lposavec.reqify.enums.RecruitmentRole;
import hr.algebra.rdojauf.lposavec.reqify.model.*;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyStageRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.AllowedStageTransitionRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyAssignmentRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.ApplicationRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.UserRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.AuditLogRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.VacancyStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class VacancyServiceImpl implements VacancyService {
    private final VacancyRepository repository;
    private final VacancyStageRepository stageRepository;
    private final AllowedStageTransitionRepository transitionRepository;
    private final VacancyAssignmentRepository assignmentRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public VacancyServiceImpl(
            VacancyRepository repository,
            VacancyStageRepository stageRepository,
            AllowedStageTransitionRepository transitionRepository,
            VacancyAssignmentRepository assignmentRepository,
            ApplicationRepository applicationRepository,
            UserRepository userRepository,
            AuditLogRepository auditLogRepository) {
        this.repository = repository;
        this.stageRepository = stageRepository;
        this.transitionRepository = transitionRepository;
        this.assignmentRepository = assignmentRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public List<VacancyDto> getAll() {
        return repository.findAll().stream()
                .map(vacancy -> new VacancyDto(vacancy.getId(), vacancy.getReference(), vacancy.getTitle()))
                .toList();
    }

    @Override
    public VacancyDto getById(Integer id) {
        return repository.findById(id)
                .map(vacancy -> new VacancyDto(vacancy.getId(), vacancy.getReference(), vacancy.getTitle()))
                .orElseThrow(() -> new EntityNotFoundException("Vacancy not found: " + id));
    }

    @Override
    public VacancyDto save(VacancyDto dto) {
        Vacancy vacancy = new Vacancy();
        vacancy.setReference(dto.reference());
        vacancy.setTitle(dto.title());
        vacancy.setDepartment("Not specified");
        vacancy.setLocation("Not specified");
        vacancy.setStatus(VacancyStatus.DRAFT);
        vacancy.setHiringManagerId(1);
        return toDto(repository.save(vacancy));
    }

    @Override
    public VacancyDto update(Integer id, VacancyDto dto) {
        Vacancy vacancy = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vacancy not found: " + id));
        vacancy.setReference(dto.reference());
        vacancy.setTitle(dto.title());
        return toDto(repository.save(vacancy));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Vacancy not found: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public VacancyDto changeStatus(Integer id, String status) {
        Vacancy vacancy = getVacancy(id);
        VacancyStatus nextStatus = VacancyStatus.valueOf(status);
        if (nextStatus == VacancyStatus.OPEN && vacancy.getStatus() != VacancyStatus.DRAFT
                && vacancy.getStatus() != VacancyStatus.PAUSED) {
            throw new IllegalStateException("Only draft or paused vacancies can be published");
        }
        if (nextStatus == VacancyStatus.PAUSED && vacancy.getStatus() != VacancyStatus.OPEN) {
            throw new IllegalStateException("Only open vacancies can be paused");
        }
        if (nextStatus == VacancyStatus.CLOSED && vacancy.getStatus() == VacancyStatus.ARCHIVED) {
            throw new IllegalStateException("Archived vacancies cannot be closed");
        }
        vacancy.setStatus(nextStatus);
        return toDto(repository.save(vacancy));
    }

    @Override
    public List<VacancyStageDto> getStages(Integer vacancyId) {
        getVacancy(vacancyId);
        return stageRepository.findAllByVacancy_IdOrderByDisplayOrderAsc(vacancyId).stream()
                .map(this::toStageDto)
                .toList();
    }

    @Override
    @Transactional
    public VacancyStageDto addStage(Integer vacancyId, VacancyStageRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Stage request is required");
        }
        Vacancy vacancy = getVacancy(vacancyId);
        VacancyStage stage = new VacancyStage();
        stage.setVacancy(vacancy);
        applyStageRequest(stage, request, true);
        if (request.displayOrder() == null) {
            stage.setDisplayOrder(stageRepository.findAllByVacancy_IdOrderByDisplayOrderAsc(vacancyId)
                    .size());
        }
        return toStageDto(stageRepository.save(stage));
    }

    @Override
    @Transactional
    public VacancyStageDto updateStage(Integer vacancyId, Integer stageId, VacancyStageRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Stage request is required");
        }
        VacancyStage stage = getStage(vacancyId, stageId);
        applyStageRequest(stage, request, false);
        return toStageDto(stageRepository.save(stage));
    }

    @Override
    @Transactional
    public void deleteStage(Integer vacancyId, Integer stageId) {
        VacancyStage stage = getStage(vacancyId, stageId);
        if (applicationRepository.existsByCurrentStage_Id(stageId)) {
            throw new IllegalStateException("Cannot delete a stage currently used by an application");
        }
        transitionRepository.deleteAllBySourceStage_Id(stageId);
        transitionRepository.deleteAllByTargetStage_Id(stageId);
        stageRepository.delete(stage);
    }

    @Override
    @Transactional
    public List<VacancyStageDto> reorderStages(Integer vacancyId, List<Integer> stageIds) {
        if (stageIds == null || stageIds.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Stage order must contain valid stage IDs");
        }
        getVacancy(vacancyId);
        List<VacancyStage> stages = stageRepository.findAllByVacancy_IdOrderByDisplayOrderAsc(vacancyId);
        Set<Integer> suppliedIds = Set.copyOf(stageIds);
        Set<Integer> existingIds = stages.stream().map(VacancyStage::getId).collect(Collectors.toSet());
        if (stageIds.size() != suppliedIds.size() || !existingIds.equals(suppliedIds)) {
            throw new IllegalArgumentException("Stage order must contain every stage ID exactly once");
        }
        Map<Integer, VacancyStage> byId = stages.stream()
                .collect(Collectors.toMap(VacancyStage::getId, Function.identity()));
        List<VacancyStage> reordered = new ArrayList<>();
        for (int index = 0; index < stageIds.size(); index++) {
            VacancyStage stage = byId.get(stageIds.get(index));
            stage.setDisplayOrder(index);
            reordered.add(stage);
        }
        stageRepository.saveAll(reordered);
        return reordered.stream().map(this::toStageDto).toList();
    }

    @Override
    public List<AllowedStageTransitionDto> getTransitions(Integer vacancyId) {
        getVacancy(vacancyId);
        return transitionRepository.findAllBySourceStage_Vacancy_Id(vacancyId).stream()
                .map(this::toTransitionDto)
                .toList();
    }

    @Override
    @Transactional
    public AllowedStageTransitionDto addTransition(
            Integer vacancyId, AllowedStageTransitionRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Transition request is required");
        }
        AllowedStageTransition transition = new AllowedStageTransition();
        applyTransitionRequest(transition, vacancyId, request);
        return toTransitionDto(transitionRepository.save(transition));
    }

    @Override
    @Transactional
    public AllowedStageTransitionDto updateTransition(
            Integer vacancyId, Integer transitionId, AllowedStageTransitionRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Transition request is required");
        }
        AllowedStageTransition transition = transitionRepository.findById(transitionId)
                .filter(existing -> existing.getSourceStage().getVacancy().getId().equals(vacancyId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transition not found for vacancy: " + vacancyId + ", transition: " + transitionId));
        applyTransitionRequest(transition, vacancyId, request);
        return toTransitionDto(transitionRepository.save(transition));
    }

    @Override
    @Transactional
    public void deleteTransition(Integer vacancyId, Integer transitionId) {
        AllowedStageTransition transition = transitionRepository.findById(transitionId)
                .filter(existing -> existing.getSourceStage().getVacancy().getId().equals(vacancyId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transition not found for vacancy: " + vacancyId + ", transition: " + transitionId));
        transitionRepository.delete(transition);
    }

    @Override
    public List<VacancyAssignmentDto> getAssignments(Integer vacancyId) {
        getVacancy(vacancyId);
        return assignmentRepository.findAllByVacancy_Id(vacancyId).stream()
                .map(this::toAssignmentDto)
                .toList();
    }

    @Override
    @Transactional
    public VacancyAssignmentDto addAssignment(Integer vacancyId, VacancyAssignmentDto request) {
        if (request == null || request.userId() == null || request.role() == null) {
            throw new IllegalArgumentException("Assignment userId and role are required");
        }
        Vacancy vacancy = getVacancy(vacancyId);
        RecruitmentRole role = RecruitmentRole.valueOf(request.role());
        if (assignmentRepository.existsByVacancy_IdAndUser_IdAndRole(vacancyId, request.userId(), role)) {
            throw new IllegalArgumentException("User is already assigned this role on the vacancy");
        }
        VacancyAssignment assignment = new VacancyAssignment();
        assignment.setVacancy(vacancy);
        assignment.setUser(userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.userId())));
        assignment.setRole(role);
        return toAssignmentDto(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public void deleteAssignment(Integer vacancyId, Integer assignmentId) {
        VacancyAssignment assignment = assignmentRepository.findById(assignmentId)
                .filter(existing -> existing.getVacancy().getId().equals(vacancyId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Assignment not found for vacancy: " + vacancyId + ", assignment: " + assignmentId));
        assignmentRepository.delete(assignment);
    }

    @Override
    public VacancyStatisticsDto getStatistics(Integer vacancyId) {
        getVacancy(vacancyId);
        List<hr.algebra.rdojauf.lposavec.reqify.model.Application> applications =
                applicationRepository.findAllByVacancy_Id(vacancyId);
        Map<String, Long> counts = applications.stream().collect(Collectors.groupingBy(
                application -> application.getStatus().name(), Collectors.counting()));
        return new VacancyStatisticsDto(vacancyId, applications.size(), Map.copyOf(counts));
    }

    @Override
    public List<AuditLogDto> getActivity(Integer vacancyId) {
        getVacancy(vacancyId);
        return auditLogRepository
                .findAllByResourceTypeAndResourceIdOrderByCreatedAtDesc("VACANCY", vacancyId).stream()
                .map(this::toAuditLogDto)
                .toList();
    }

    private VacancyDto toDto(Vacancy vacancy) {
        return new VacancyDto(vacancy.getId(), vacancy.getReference(), vacancy.getTitle());
    }

    private Vacancy getVacancy(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vacancy not found: " + id));
    }

    private VacancyStage getStage(Integer vacancyId, Integer stageId) {
        return stageRepository.findById(stageId)
                .filter(stage -> stage.getVacancy().getId().equals(vacancyId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Stage not found for vacancy: " + vacancyId + ", stage: " + stageId));
    }

    private void applyStageRequest(VacancyStage stage, VacancyStageRequestDto request, boolean creating) {
        if (request == null) {
            throw new IllegalArgumentException("Stage request is required");
        }
        if (creating && (request.key() == null || request.key().isBlank())) {
            throw new IllegalArgumentException("Stage key must not be blank");
        }
        if (request.key() != null) {
            stage.setKey(request.key());
        }
        if (request.displayOrder() != null) {
            if (request.displayOrder() < 0) {
                throw new IllegalArgumentException("Stage displayOrder must be non-negative");
            }
            stage.setDisplayOrder(request.displayOrder());
        }
        if (request.ownerRole() != null) {
            stage.setOwnerRole(RecruitmentRole.valueOf(request.ownerRole()));
        } else if (creating) {
            throw new IllegalArgumentException("Stage ownerRole is required");
        }
        if (request.terminal() != null) {
            stage.setTerminal(request.terminal());
        }
        if (request.requiredFields() != null) {
            stage.setRequiredFields(Set.copyOf(request.requiredFields()));
        }
    }

    private void applyTransitionRequest(
            AllowedStageTransition transition,
            Integer vacancyId,
            AllowedStageTransitionRequestDto request) {
        if (request.sourceStageId() == null || request.targetStageId() == null) {
            throw new IllegalArgumentException("Source and target stage IDs are required");
        }
        VacancyStage source = getStage(vacancyId, request.sourceStageId());
        VacancyStage target = getStage(vacancyId, request.targetStageId());
        if (source.getId().equals(target.getId())) {
            throw new IllegalArgumentException("A stage transition must target a different stage");
        }
        transition.setSourceStage(source);
        transition.setTargetStage(target);
        Set<String> roleNames = request.permittedRoles() == null ? Set.of() : request.permittedRoles();
        transition.setPermittedRoles(roleNames.isEmpty()
                ? EnumSet.noneOf(RecruitmentRole.class)
                : roleNames.stream()
                        .map(RecruitmentRole::valueOf)
                        .collect(Collectors.toCollection(() -> EnumSet.noneOf(RecruitmentRole.class))));
        transition.setCommentRequired(request.commentRequired());
        transition.setReviewRequired(request.reviewRequired());
    }

    private VacancyStageDto toStageDto(VacancyStage stage) {
        return new VacancyStageDto(
                stage.getId(),
                stage.getVacancy().getId(),
                stage.getKey(),
                stage.getDisplayOrder(),
                stage.getOwnerRole().name(),
                stage.isTerminal(),
                Set.copyOf(stage.getRequiredFields()));
    }

    private AllowedStageTransitionDto toTransitionDto(AllowedStageTransition transition) {
        return new AllowedStageTransitionDto(
                transition.getId(),
                transition.getSourceStage().getId(),
                transition.getTargetStage().getId(),
                transition.getPermittedRoles().stream().map(Enum::name).collect(Collectors.toUnmodifiableSet()),
                transition.isCommentRequired(),
                transition.isReviewRequired());
    }

    private VacancyAssignmentDto toAssignmentDto(VacancyAssignment assignment) {
        return new VacancyAssignmentDto(
                assignment.getId(),
                assignment.getVacancy().getId(),
                assignment.getUser().getId(),
                assignment.getRole().name());
    }

    private AuditLogDto toAuditLogDto(AuditLog log) {
        return new AuditLogDto(
                log.getId(),
                log.getAction(),
                log.getActorUserId(),
                log.getResourceType(),
                log.getResourceId(),
                log.getCreatedAt());
    }
}
