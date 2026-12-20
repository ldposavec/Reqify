package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.VacancyRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.VacancyStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.Vacancy;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VacancyServiceImpl implements VacancyService {
    private final VacancyRepository repository;

    public VacancyServiceImpl(VacancyRepository repository) {
        this.repository = repository;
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

    private VacancyDto toDto(Vacancy vacancy) {
        return new VacancyDto(vacancy.getId(), vacancy.getReference(), vacancy.getTitle());
    }
}
