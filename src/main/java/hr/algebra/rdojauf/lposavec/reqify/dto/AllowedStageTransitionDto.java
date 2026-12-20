package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Set;

public record AllowedStageTransitionDto(
        Integer id,
        Integer sourceStageId,
        Integer targetStageId,
        Set<String> permittedRoles,
        boolean commentRequired,
        boolean reviewRequired) {}
