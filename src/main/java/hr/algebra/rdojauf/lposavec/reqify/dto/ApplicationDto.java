package hr.algebra.rdojauf.lposavec.reqify.dto;
public record ApplicationDto(
        Integer id,
        String reference,
        Integer candidateId,
        Integer vacancyId,
        Integer currentStageId,
        String status) {}
