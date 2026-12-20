package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AllowedStageTransitionRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.AuditLogDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyAssignmentDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStageRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyStatisticsDto;

import java.util.List;

public interface VacancyService {
    List<VacancyDto> getAll();
    VacancyDto getById(Integer id);
    VacancyDto save(VacancyDto dto);
    VacancyDto update(Integer id, VacancyDto dto);
    void deleteById(Integer id);
    VacancyDto changeStatus(Integer id, String status);
    List<VacancyStageDto> getStages(Integer vacancyId);
    VacancyStageDto addStage(Integer vacancyId, VacancyStageRequestDto request);
    VacancyStageDto updateStage(Integer vacancyId, Integer stageId, VacancyStageRequestDto request);
    void deleteStage(Integer vacancyId, Integer stageId);
    List<VacancyStageDto> reorderStages(Integer vacancyId, List<Integer> stageIds);
    List<AllowedStageTransitionDto> getTransitions(Integer vacancyId);
    AllowedStageTransitionDto addTransition(Integer vacancyId, AllowedStageTransitionRequestDto request);
    AllowedStageTransitionDto updateTransition(
            Integer vacancyId, Integer transitionId, AllowedStageTransitionRequestDto request);
    void deleteTransition(Integer vacancyId, Integer transitionId);
    List<VacancyAssignmentDto> getAssignments(Integer vacancyId);
    VacancyAssignmentDto addAssignment(Integer vacancyId, VacancyAssignmentDto request);
    void deleteAssignment(Integer vacancyId, Integer assignmentId);
    VacancyStatisticsDto getStatistics(Integer vacancyId);
    List<AuditLogDto> getActivity(Integer vacancyId);
}
