package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.VacancyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacancyAssignmentRepository extends JpaRepository<VacancyAssignment, Integer> {
    List<VacancyAssignment> findAllByVacancy_Id(Integer vacancyId);
    boolean existsByIdAndVacancy_Id(Integer id, Integer vacancyId);
    boolean existsByVacancy_IdAndUser_IdAndRole(Integer vacancyId, Integer userId,
            hr.algebra.rdojauf.lposavec.reqify.enums.RecruitmentRole role);
}
