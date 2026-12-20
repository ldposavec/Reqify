package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.LoginRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.RegisterRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.TokenResponseDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.enums.RecruitmentRole;
import hr.algebra.rdojauf.lposavec.reqify.enums.UserStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.User;
import hr.algebra.rdojauf.lposavec.reqify.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@Transactional
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;

    @Value("${security.jwt.access-token-ttl:PT15M}")
    private java.time.Duration accessTokenTtl;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public TokenResponseDto login(LoginRequestDto request) {
        if (request == null || request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("Email and password are required");
        }
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        User user = findUser(email);
        user.setLastLoginAt(Instant.now());
        return tokenService.issue(user, null, accessTokenTtl);
    }

    public TokenResponseDto register(RegisterRequestDto request) {
        if (request == null || request.email() == null || request.email().isBlank()
                || request.password() == null || request.displayName() == null
                || request.displayName().isBlank()) {
            throw new IllegalArgumentException("Email, password, and display name are required");
        }
        String email = normalizeEmail(request.email());
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        validatePassword(request.password());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        Instant now = Instant.now();
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName().trim());
        user.setRole(RecruitmentRole.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setPasswordChangeAt(now);
        user.setMfaEnabled(false);
        user = userRepository.save(user);
        return tokenService.issue(user, null, accessTokenTtl);
    }

    public TokenResponseDto refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        return tokenService.rotate(refreshToken, accessTokenTtl);
    }

    public void logout(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            tokenService.revokeSession(refreshToken);
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EntityNotFoundException("Authenticated user no longer exists"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePassword(String password) {
        int byteLength = password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        if (password.length() < 8 || byteLength > 72) {
            throw new IllegalArgumentException("Password must be at least 8 characters and at most 72 UTF-8 bytes");
        }
    }

    public static class EmailAlreadyRegisteredException extends RuntimeException {
        public EmailAlreadyRegisteredException() {
            super("A user with this email already exists");
        }
    }

    public static class InvalidRefreshTokenException extends RuntimeException {
        public InvalidRefreshTokenException() {
            super("Refresh token is invalid or expired");
        }
    }
}
