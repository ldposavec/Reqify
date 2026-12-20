package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.StageTransition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StageTransitionRepository extends JpaRepository<StageTransition, Integer> {
    List<StageTransition> findAllByApplication_IdOrderByCreatedAtAsc(Integer applicationId);
    Optional<StageTransition> findByIdAndApplication_Id(Integer id, Integer applicationId);
}
