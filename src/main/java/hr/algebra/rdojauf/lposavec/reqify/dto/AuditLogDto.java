package hr.algebra.rdojauf.lposavec.reqify.dto;
import java.time.Instant;
public record AuditLogDto(Integer id, String action, Integer actorUserId, String resourceType, Integer resourceId, Instant createdAt) {}
