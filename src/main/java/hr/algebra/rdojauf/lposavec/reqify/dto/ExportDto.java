package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.time.Instant;

public record ExportDto(Integer id, String resource, String format, String status, Instant createdAt) {}
