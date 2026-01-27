package rs.ac.uns.ftn.springsecurityexample.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.springsecurityexample.model.LocalViewCounter;

import java.util.Optional;

@Repository
public interface LocalViewCounterRepository extends JpaRepository<LocalViewCounter, Long> {

    Optional<LocalViewCounter> findByPostId(Long postId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT lvc FROM LocalViewCounter lvc WHERE lvc.postId = :postId")
    Optional<LocalViewCounter> findByPostIdWithLock(@Param("postId") Long postId);
}

