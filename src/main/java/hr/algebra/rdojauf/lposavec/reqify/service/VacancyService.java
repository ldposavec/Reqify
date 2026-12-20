package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;

import java.util.List;

public interface VacancyService {
    List<VacancyDto> getAll();
    VacancyDto getById(Integer id);
    VacancyDto save(VacancyDto dto);
    VacancyDto update(Integer id, VacancyDto dto);
    void deleteById(Integer id);
}
