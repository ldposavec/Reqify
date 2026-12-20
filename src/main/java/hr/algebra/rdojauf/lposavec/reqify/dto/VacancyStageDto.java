package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Set;

public record VacancyStageDto(
        Integer id,
        Integer vacancyId,
        String key,
        int displayOrder,
        String ownerRole,
        boolean terminal,
        Set<String> requiredFields) {}
