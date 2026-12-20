package hr.algebra.rdojauf.lposavec.reqify.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataExport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String resource;

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private byte[] content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
