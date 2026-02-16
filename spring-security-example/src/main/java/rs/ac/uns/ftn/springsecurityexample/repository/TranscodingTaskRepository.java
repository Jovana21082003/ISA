package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional; // ✅ DODAJ
import rs.ac.uns.ftn.springsecurityexample.model.TranscodingTask;

@Repository
public interface TranscodingTaskRepository extends JpaRepository<TranscodingTask, Long> {

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE TranscodingTask t
           SET t.status = rs.ac.uns.ftn.springsecurityexample.model.TranscodingTask.Status.PROCESSING,
               t.workerId = :workerId,
               t.startedAt = CURRENT_TIMESTAMP,
               t.attempts = t.attempts + 1
         WHERE t.id = :taskId AND t.status = rs.ac.uns.ftn.springsecurityexample.model.TranscodingTask.Status.PENDING
    """)
    int claimIfPending(@Param("taskId") Long taskId, @Param("workerId") String workerId);
}