package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.UserCreateRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.repository.UserRepository;
import hr.algebra.rdojauf.lposavec.reqify.enums.RecruitmentRole;
import hr.algebra.rdojauf.lposavec.reqify.enums.UserStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.time.Instant;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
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
    public UserDto save(UserCreateRequestDto dto) {
        if (dto == null || dto.email() == null || dto.email().isBlank()
                || dto.password() == null || dto.password().isBlank()
                || dto.displayName() == null || dto.displayName().isBlank()
                || dto.role() == null || dto.role().isBlank()) {
            throw new IllegalArgumentException("Email, password, display name, and role are required");
        }
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("A user with this email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setDisplayName(dto.displayName());
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setRole(RecruitmentRole.valueOf(dto.role()));
        user.setStatus(dto.status() == null || dto.status().isBlank()
                ? UserStatus.ACTIVE
                : UserStatus.valueOf(dto.status()));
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
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (!user.getEmail().equalsIgnoreCase(email) && repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("A user with this email already exists");
        }
        user.setEmail(email);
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
