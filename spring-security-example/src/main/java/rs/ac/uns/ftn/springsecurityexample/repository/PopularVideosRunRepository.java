package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.springsecurityexample.model.PopularVideosRun;

import java.util.Optional;

@Repository
public interface PopularVideosRunRepository extends JpaRepository<PopularVideosRun, Long> {
    Optional<PopularVideosRun> findTopByOrderByRunAtDesc();
}