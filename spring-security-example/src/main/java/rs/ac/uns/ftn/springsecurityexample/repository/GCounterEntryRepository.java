package rs.ac.uns.ftn.springsecurityexample.repository;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import rs.ac.uns.ftn.springsecurityexample.model.GCounterEntry;

import java.util.List;
import java.util.Optional;

public interface GCounterEntryRepository extends JpaRepository<GCounterEntry, Long> {

    List<GCounterEntry> findByPostId(Long postId);

    Optional<GCounterEntry> findByPostIdAndReplicaId(Long postId, String replicaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from GCounterEntry e where e.postId = :postId and e.replicaId = :replicaId")
    Optional<GCounterEntry> findForUpdate(@Param("postId") Long postId, @Param("replicaId") String replicaId);

    @Query("select distinct e.postId from GCounterEntry e")
    List<Long> findDistinctPostIds();

}
