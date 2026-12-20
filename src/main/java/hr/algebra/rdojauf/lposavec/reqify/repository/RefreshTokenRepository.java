package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.enums.UserStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByIdAndRevokedAtIsNullAndExpiresAtAfter(String id, Instant now);

    boolean existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfterAndUser_Status(
            String sessionId, Instant now, UserStatus status);

    List<RefreshToken> findAllBySessionId(String sessionId);
}
