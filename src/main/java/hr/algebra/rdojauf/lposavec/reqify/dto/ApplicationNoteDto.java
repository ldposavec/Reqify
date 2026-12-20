package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.time.Instant;

public record ApplicationNoteDto(Integer id, Integer applicationId, String content, Instant createdAt) {}
