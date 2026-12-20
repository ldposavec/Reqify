package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationNoteDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationPermissionsDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationTimelineEventDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionOptionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.StageTransitionRequestDto;

import java.util.List;
import java.util.Map;

public interface ApplicationService {
    List<ApplicationDto> getAll();
    List<ApplicationDto> getByCandidateId(Integer candidateId);
    ApplicationDto getById(Integer id);
    ApplicationDto withdraw(Integer id);
    ApplicationDto reopen(Integer id);
    List<StageTransitionOptionDto> getAvailableTransitions(Integer id);
    ApplicationDto transition(Integer id, StageTransitionRequestDto request);
    StageTransitionDto getTransition(Integer applicationId, Integer transitionId);
    List<ApplicationNoteDto> getNotes(Integer applicationId);
    ApplicationNoteDto addNote(Integer applicationId, ApplicationNoteDto note);
    ApplicationNoteDto updateNote(Integer applicationId, Integer noteId, ApplicationNoteDto note);
    void deleteNote(Integer applicationId, Integer noteId);
    Map<String, String> getAnswers(Integer applicationId);
    Map<String, String> replaceAnswers(Integer applicationId, Map<String, String> answers);
    List<ApplicationTimelineEventDto> getTimeline(Integer applicationId);
    ApplicationPermissionsDto getPermissions(Integer applicationId);
    ApplicationDto save(ApplicationDto dto);
    ApplicationDto update(Integer id, ApplicationDto dto);
    void deleteById(Integer id);
}
