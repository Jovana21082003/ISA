package rs.ac.uns.ftn.springsecurityexample.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByOrderByCreatedAtDesc();
    List<Post> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Post p WHERE p.id = :id")
    Optional<Post> findByIdWithLock(@Param("id") Long id);

    @Query("SELECT p FROM Post p WHERE p.scheduledAt IS NULL OR p.scheduledAt <= CURRENT_TIMESTAMP ORDER BY p.createdAt DESC")
    List<Post> findAllAvailableOrderByCreatedAtDesc();

    // samo dostupni postovi tog user-a (za tudj profil)
    @Query("SELECT p FROM Post p WHERE p.user.id = :userId AND (p.scheduledAt IS NULL OR p.scheduledAt <= CURRENT_TIMESTAMP) ORDER BY p.createdAt DESC")
    List<Post> findUserAvailableOrderByCreatedAtDesc(@Param("userId") Long userId);

    // svi postovi tog user-a (za njegov profil)
    @Query("SELECT p FROM Post p WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    List<Post> findUserAllOrderByCreatedAtDesc(@Param("userId") Long userId);

    List<Post> findByThumbnailCompressedFalseAndCreatedAtBefore(LocalDateTime cutoff);

}

