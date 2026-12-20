package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Set;

public record StageTransitionOptionDto(
        Integer id,
        Integer targetStageId,
        String targetStageKey,
        Set<String> permittedRoles,
        boolean commentRequired,
        boolean reviewRequired) {}
