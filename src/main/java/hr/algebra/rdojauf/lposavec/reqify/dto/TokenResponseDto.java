package hr.algebra.rdojauf.lposavec.reqify.dto;

public record TokenResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserDto user) {}
