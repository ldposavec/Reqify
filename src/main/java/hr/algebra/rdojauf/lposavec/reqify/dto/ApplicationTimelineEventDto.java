package hr.algebra.rdojauf.lposavec.reqify.dto;

import java.time.Instant;

public record ApplicationTimelineEventDto(Instant timestamp, String type, String description) {}
