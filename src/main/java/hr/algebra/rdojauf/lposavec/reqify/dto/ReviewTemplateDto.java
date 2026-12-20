package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.List;

public record ReviewTemplateDto(
        Integer id,
        String name,
        String description,
        String type,
        List<String> criteria,
        boolean published) {}
