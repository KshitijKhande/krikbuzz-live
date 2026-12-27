
package backend.repository;

import backend.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByMatchIdAndUserIdAndInningsAndOverNumber(
        Long matchId,
        Long userId,
        int innings,
        int overNumber
    );

    List<Prediction> findByMatchIdAndInningsAndOverNumber(
        Long matchId,
        int innings,
        int overNumber
    );

    List<Prediction> findByMatchId(Long matchId);
}
