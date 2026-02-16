package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosEntry;

import java.util.List;

@Repository
public interface PopularVideosEntryRepository extends JpaRepository<PopularVideosEntry, Long> {
    List<PopularVideosEntry> findByRunIdOrderByRankAsc(Long runId);
}