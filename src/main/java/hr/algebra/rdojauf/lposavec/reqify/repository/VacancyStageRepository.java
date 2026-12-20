package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.VacancyStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VacancyStageRepository extends JpaRepository<VacancyStage, Integer> {
    java.util.List<VacancyStage> findAllByVacancy_IdOrderByDisplayOrderAsc(Integer vacancyId);
    boolean existsByIdAndVacancy_Id(Integer id, Integer vacancyId);
}
