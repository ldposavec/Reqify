package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.UserRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.RecruitmentRole;
import hr.algebra.rdojauf.lposavec.reqify.enums.UserStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<UserDto> getAll() {
        return repository.findAll().stream()
                .map(user -> new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                        user.getRole().name(), user.getStatus().name()))
                .toList();
    }

    @Override
    public UserDto getById(Integer id) {
        return repository.findById(id)
                .map(user -> new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                        user.getRole().name(), user.getStatus().name()))
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    @Override
    public UserDto save(UserDto dto) {
        User user = new User();
        user.setEmail(dto.email());
        user.setDisplayName(dto.displayName());
        user.setPasswordHash("change-me");
        user.setRole(RecruitmentRole.valueOf(dto.role()));
        user.setStatus(UserStatus.valueOf(dto.status()));
        Instant now = Instant.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setMfaEnabled(false);
        return toDto(repository.save(user));
    }

    @Override
    public UserDto update(Integer id, UserDto dto) {
        User user = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        user.setEmail(dto.email());
        user.setDisplayName(dto.displayName());
        user.setRole(RecruitmentRole.valueOf(dto.role()));
        user.setStatus(UserStatus.valueOf(dto.status()));
        user.setUpdatedAt(Instant.now());
        return toDto(repository.save(user));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("User not found: " + id);
        }
        repository.deleteById(id);
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                user.getRole().name(), user.getStatus().name());
    }
}
