package hr.algebra.rdojauf.lposavec.reqify.model;

import hr.algebra.rdojauf.lposavec.reqify.enums.ReviewType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewType type;

    @ElementCollection
    @CollectionTable(name = "review_template_criteria", joinColumns = @JoinColumn(name = "template_id"))
    @OrderColumn(name = "display_order")
    @Column(nullable = false)
    private List<String> criteria = new ArrayList<>();

    @Column(nullable = false)
    private boolean published;
}
