package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.LoginRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.LogoutRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.RefreshTokenRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.RegisterRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.TokenResponseDto;
import hr.algebra.rdojauf.lposavec.reqify.service.AuthenticationService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService service;

    public AuthenticationController(AuthenticationService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDto> login(@RequestBody LoginRequestDto request) {
        try {
            return ResponseEntity.ok(service.login(request));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().<TokenResponseDto>build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDto request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
        } catch (AuthenticationService.EmailAlreadyRegisteredException | DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("An account with this email already exists"));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenRequestDto request) {
        try {
            return ResponseEntity.ok(service.refresh(request == null ? null : request.refreshToken()));
        } catch (AuthenticationService.InvalidRefreshTokenException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Refresh token is invalid or expired"));
        }
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody(required = false) LogoutRequestDto request) {
        service.logout(request == null ? null : request.refreshToken());
    }

    public record ErrorResponse(String message) {}
}
