package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;

import java.util.List;

public interface ApplicationService {
    List<ApplicationDto> getAll();
    ApplicationDto getById(Integer id);
    ApplicationDto save(ApplicationDto dto);
    ApplicationDto update(Integer id, ApplicationDto dto);
    void deleteById(Integer id);
}
