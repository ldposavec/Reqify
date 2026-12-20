package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.time.Instant;

public record StageTransitionDto(
        Integer id,
        Integer applicationId,
        Integer previousStageId,
        Integer newStageId,
        Integer actorUserId,
        String actorRole,
        String comment,
        Instant createdAt) {}
