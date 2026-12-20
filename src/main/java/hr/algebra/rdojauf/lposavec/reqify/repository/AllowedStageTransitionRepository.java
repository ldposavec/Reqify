package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.AllowedStageTransition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AllowedStageTransitionRepository extends JpaRepository<AllowedStageTransition, Integer> {
    List<AllowedStageTransition> findAllBySourceStage_Vacancy_Id(Integer vacancyId);
    void deleteAllBySourceStage_Id(Integer stageId);
    void deleteAllByTargetStage_Id(Integer stageId);
}
