package hr.algebra.rdojauf.lposavec.reqify.dto;

public record ApplicationPermissionsDto(
        boolean withdrawAllowed,
        boolean reopenAllowed,
        boolean editAnswersAllowed,
        boolean transitionAllowed) {}
