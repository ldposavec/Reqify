package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Set;

public record AllowedStageTransitionRequestDto(
        Integer sourceStageId,
        Integer targetStageId,
        Set<String> permittedRoles,
        boolean commentRequired,
        boolean reviewRequired) {}
