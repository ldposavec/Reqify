package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Set;

public record VacancyStageRequestDto(
        String key,
        Integer displayOrder,
        String ownerRole,
        Boolean terminal,
        Set<String> requiredFields) {}
