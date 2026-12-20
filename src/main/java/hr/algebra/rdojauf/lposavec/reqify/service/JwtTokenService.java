package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.TokenResponseDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.enums.UserStatus;
import hr.algebra.rdojauf.lposavec.reqify.model.RefreshToken;
import hr.algebra.rdojauf.lposavec.reqify.model.User;
import hr.algebra.rdojauf.lposavec.reqify.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@Transactional
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final JwtDecoder refreshDecoder;
    private final RefreshTokenRepository refreshTokens;

    @Value("${security.jwt.refresh-token-ttl:P30D}")
    private Duration refreshTokenTtl;

    public JwtTokenService(
            JwtEncoder encoder,
            @Qualifier("refreshJwtDecoder") JwtDecoder refreshDecoder,
            RefreshTokenRepository refreshTokens) {
        this.encoder = encoder;
        this.refreshDecoder = refreshDecoder;
        this.refreshTokens = refreshTokens;
    }

    public TokenResponseDto issue(User user, String sessionId, Duration accessTokenTtl) {
        if (accessTokenTtl == null || accessTokenTtl.isZero() || accessTokenTtl.isNegative()
                || refreshTokenTtl == null || refreshTokenTtl.isZero() || refreshTokenTtl.isNegative()) {
            throw new IllegalStateException("Access and refresh token lifetimes must be positive");
        }
        Instant now = Instant.now();
        String effectiveSessionId = sessionId == null ? UUID.randomUUID().toString() : sessionId;
        String refreshId = UUID.randomUUID().toString();
        Instant refreshExpiresAt = now.plus(refreshTokenTtl);
        String refreshToken = encode(user, effectiveSessionId, refreshId, "refresh", now, refreshExpiresAt);

        RefreshToken storedToken = new RefreshToken();
        storedToken.setId(refreshId);
        storedToken.setSessionId(effectiveSessionId);
        storedToken.setUser(user);
        storedToken.setTokenHash(hash(refreshToken));
        storedToken.setCreatedAt(now);
        storedToken.setExpiresAt(refreshExpiresAt);
        refreshTokens.save(storedToken);

        Instant accessExpiresAt = now.plus(accessTokenTtl);
        String accessToken = encode(
                user, effectiveSessionId, UUID.randomUUID().toString(), "access", now, accessExpiresAt);

        return new TokenResponseDto(
                accessToken,
                refreshToken,
                "Bearer",
                accessTokenTtl.toSeconds(),
                new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                        user.getRole().name(), user.getStatus().name()));
    }

    public TokenResponseDto rotate(String rawRefreshToken, Duration accessTokenTtl) {
        Jwt claims = decodeRefresh(rawRefreshToken);
        String refreshId = claims.getId();
        String sessionId = claims.getClaimAsString("sid");
        if (refreshId == null || sessionId == null
                || !"refresh".equals(claims.getClaimAsString("token_use"))) {
            throw new AuthenticationService.InvalidRefreshTokenException();
        }

        Instant now = Instant.now();
        RefreshToken existing = refreshTokens.findByIdAndRevokedAtIsNullAndExpiresAtAfter(refreshId, now)
                .orElseThrow(AuthenticationService.InvalidRefreshTokenException::new);
        if (!existing.getSessionId().equals(sessionId)
                || !MessageDigest.isEqual(
                        existing.getTokenHash().getBytes(StandardCharsets.US_ASCII),
                        hash(rawRefreshToken).getBytes(StandardCharsets.US_ASCII))
                || existing.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new AuthenticationService.InvalidRefreshTokenException();
        }
        existing.setRevokedAt(now);
        refreshTokens.save(existing);
        return issue(existing.getUser(), sessionId, accessTokenTtl);
    }

    public void revokeSession(String rawRefreshToken) {
        final Jwt claims;
        try {
            claims = decodeRefresh(rawRefreshToken);
        } catch (AuthenticationService.InvalidRefreshTokenException exception) {
            return;
        }
        if (!"refresh".equals(claims.getClaimAsString("token_use"))
                || claims.getId() == null
                || claims.getClaimAsString("sid") == null) {
            return;
        }
        RefreshToken stored = refreshTokens.findById(claims.getId()).orElse(null);
        if (stored == null
                || !stored.getSessionId().equals(claims.getClaimAsString("sid"))
                || !MessageDigest.isEqual(
                        stored.getTokenHash().getBytes(StandardCharsets.US_ASCII),
                        hash(rawRefreshToken).getBytes(StandardCharsets.US_ASCII))) {
            return;
        }
        Instant now = Instant.now();
        refreshTokens.findAllBySessionId(stored.getSessionId()).stream()
                .filter(token -> token.getRevokedAt() == null)
                .forEach(token -> token.setRevokedAt(now));
    }

    private Jwt decodeRefresh(String rawRefreshToken) {
        try {
            return refreshDecoder.decode(rawRefreshToken);
        } catch (JwtException exception) {
            throw new AuthenticationService.InvalidRefreshTokenException();
        }
    }

    private String encode(
            User user,
            String sessionId,
            String tokenId,
            String tokenUse,
            Instant issuedAt,
            Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("reqify")
                .subject(user.getEmail())
                .id(tokenId)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("uid", user.getId())
                .claim("role", user.getRole().name())
                .claim("sid", sessionId)
                .claim("token_use", tokenUse)
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
