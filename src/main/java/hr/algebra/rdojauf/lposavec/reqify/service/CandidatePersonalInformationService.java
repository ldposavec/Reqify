package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.CandidatePersonalInformationDto;

import java.util.List;

public interface CandidatePersonalInformationService {
    List<CandidatePersonalInformationDto> getAll();
    CandidatePersonalInformationDto getById(Integer id);
    CandidatePersonalInformationDto save(CandidatePersonalInformationDto dto);
    CandidatePersonalInformationDto update(Integer id, CandidatePersonalInformationDto dto);
    void deleteById(Integer id);
}
