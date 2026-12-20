package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.util.Map;

public record VacancyStatisticsDto(Integer vacancyId, long totalApplications, Map<String, Long> applicationsByStatus) {}
