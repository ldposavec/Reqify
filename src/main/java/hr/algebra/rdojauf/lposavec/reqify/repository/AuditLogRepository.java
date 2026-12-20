package hr.algebra.rdojauf.lposavec.reqify.repository;
import java.util.List;

import hr.algebra.rdojauf.lposavec.reqify.model.AuditLog;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {
    List<AuditLog> findAllByResourceTypeAndResourceIdOrderByCreatedAtDesc(String resourceType, Integer resourceId);
}
