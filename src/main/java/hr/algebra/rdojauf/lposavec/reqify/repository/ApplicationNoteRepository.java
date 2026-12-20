package hr.algebra.rdojauf.lposavec.reqify.repository;

import hr.algebra.rdojauf.lposavec.reqify.model.ApplicationNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationNoteRepository extends JpaRepository<ApplicationNote, Integer> {
    List<ApplicationNote> findAllByApplication_IdOrderByCreatedAtAsc(Integer applicationId);
}
