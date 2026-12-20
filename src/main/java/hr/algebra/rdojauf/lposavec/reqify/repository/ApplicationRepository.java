package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.Application;
import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Integer> {
    List<Application> findAllByCandidate_Id(Integer candidateId);
    List<Application> findAllByVacancy_Id(Integer vacancyId);
    boolean existsByCurrentStage_Id(Integer stageId);
}
