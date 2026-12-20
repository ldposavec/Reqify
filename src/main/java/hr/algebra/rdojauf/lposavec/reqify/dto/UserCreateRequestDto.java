package hr.algebra.rdojauf.lposavec.reqify.dto;

public record UserCreateRequestDto(
        String email,
        String password,
        String displayName,
        String role,
        String status) {}
