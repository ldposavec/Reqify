package hr.algebra.rdojauf.lposavec.reqify.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String action;

    private Integer actorUserId;
    private String resourceType;
    private Integer resourceId;

    @Column(length = 8000)
    private String details;

    @Column(nullable = false)
    private Instant createdAt;
}
