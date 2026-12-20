package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.time.Instant;

public record CvExtractionDto(
        Integer id,
        Integer documentId,
        Integer candidateId,
        String status,
        String extractorVersion,
        String structuredPayload,
        String failureCode,
        Instant createdAt,
        Instant completedAt,
        Instant confirmedAt) {}
