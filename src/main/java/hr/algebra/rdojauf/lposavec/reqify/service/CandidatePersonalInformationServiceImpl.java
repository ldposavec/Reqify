package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.CandidatePersonalInformationDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.CandidatePersonalInformationRepository;
import hr.algebra.rdojauf.lposavec.reqify.repository.CandidateRepository;
import hr.algebra.rdojauf.lposavec.reqify.model.CandidatePersonalInformation;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class CandidatePersonalInformationServiceImpl implements CandidatePersonalInformationService {
    private final CandidatePersonalInformationRepository repository;
    private final CandidateRepository candidateRepository;

    public CandidatePersonalInformationServiceImpl(
            CandidatePersonalInformationRepository repository,
            CandidateRepository candidateRepository) {
        this.repository = repository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public List<CandidatePersonalInformationDto> getAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public CandidatePersonalInformationDto getById(Integer id) {
        return repository.findById(id).map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Candidate personal information not found: " + id));
    }

    @Override
    public CandidatePersonalInformationDto save(CandidatePersonalInformationDto dto) {
        var candidate = candidateRepository.findById(dto.candidateId())
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found: " + dto.candidateId()));
        CandidatePersonalInformation information = new CandidatePersonalInformation();
        information.setCandidate(candidate);
        information.setFirstName(dto.firstName());
        information.setLastName(dto.lastName());
        information.setEmail(dto.email());
        information.setPhoneNumber(dto.phoneNumber());
        Instant now = Instant.now();
        information.setCreatedAt(now);
        information.setUpdatedAt(now);
        return toDto(repository.save(information));
    }

    @Override
    public CandidatePersonalInformationDto update(
            Integer id, CandidatePersonalInformationDto dto) {
        CandidatePersonalInformation information = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Candidate personal information not found: " + id));
        information.setFirstName(dto.firstName());
        information.setLastName(dto.lastName());
        information.setEmail(dto.email());
        information.setPhoneNumber(dto.phoneNumber());
        information.setUpdatedAt(Instant.now());
        return toDto(repository.save(information));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Candidate personal information not found: " + id);
        }
        repository.deleteById(id);
    }

    private CandidatePersonalInformationDto toDto(
            hr.algebra.rdojauf.lposavec.reqify.model.CandidatePersonalInformation information) {
        Integer candidateId = information.getCandidate() == null ? null : information.getCandidate().getId();
        return new CandidatePersonalInformationDto(
                candidateId,
                information.getFirstName(),
                information.getLastName(),
                information.getEmail(),
                information.getPhoneNumber());
    }
}
