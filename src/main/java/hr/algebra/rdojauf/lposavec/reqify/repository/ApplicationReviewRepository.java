package hr.algebra.rdojauf.lposavec.reqify.repository;
import hr.algebra.rdojauf.lposavec.reqify.model.ApplicationReview;
import hr.algebra.rdojauf.lposavec.reqify.enums.ReviewStatus;
import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public interface ApplicationReviewRepository extends JpaRepository<ApplicationReview, Integer> {
    List<ApplicationReview> findAllByApplication_Id(Integer applicationId);
    boolean existsByApplication_IdAndStatus(Integer applicationId, ReviewStatus status);
}
