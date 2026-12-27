package backend.repository;

import backend.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
        Long matchId, Long seq
    );

    List<Ball> findByMatchIdOrderBySeqAsc(Long matchId);

    long countByMatchId(Long matchId);

    Optional<Ball> findTopByMatchIdOrderBySeqDesc(Long matchId);
}