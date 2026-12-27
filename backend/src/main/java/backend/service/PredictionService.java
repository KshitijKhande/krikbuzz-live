
package backend.service;

import backend.entity.*;
import backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final BallRepository ballRepository;

    public PredictionService(
        PredictionRepository predictionRepository,
        MatchRepository matchRepository,
        UserRepository userRepository,
        BallRepository ballRepository
    ) {
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.ballRepository = ballRepository;
    }

    @Transactional
    public Map<String, Object> submitPrediction(
        Long matchId,
        String email,
        int innings,
        int overNumber,
        String bucket
    ) {
        if (innings < 1 || overNumber < 1) {
            throw new IllegalArgumentException("Invalid innings or over");
        }

        if (!Set.of("0-5", "6-10", "11+").contains(bucket)) {
            throw new IllegalArgumentException("Invalid prediction bucket");
        }

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        if (overNumber > match.getTotalOvers()) {
            throw new IllegalArgumentException("Invalid over number");
        }

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Ball> balls =
            ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        boolean started = balls.stream().anyMatch(ball ->
            ball.getInnings() == innings &&
            ball.getOverNumber() == overNumber
        );

        if (started) {
            throw new IllegalArgumentException(
                "Predictions are locked. This over has started."
            );
        }

        if (overNumber > 1) {
            long previousLegalBalls = balls.stream()
                .filter(ball ->
                    ball.getInnings() == innings &&
                    ball.getOverNumber() == overNumber - 1 &&
                    ball.isLegalDelivery()
                ).count();

            if (previousLegalBalls < 6) {
                throw new IllegalArgumentException(
                    "The previous over is not completed yet."
                );
            }
        }

        if (predictionRepository
            .findByMatchIdAndUserIdAndInningsAndOverNumber(
                matchId, user.getId(), innings, overNumber
            ).isPresent()) {
            throw new IllegalArgumentException(
                "You have already predicted this over."
            );
        }

        Prediction prediction = new Prediction();
        prediction.setMatch(match);
        prediction.setUser(user);
        prediction.setInnings(innings);
        prediction.setOverNumber(overNumber);
        prediction.setBucket(bucket);
        prediction.setPoints(0);

        predictionRepository.save(prediction);

        return Map.of(
            "message", "Prediction submitted successfully",
            "innings", innings,
            "over", overNumber,
            "bucket", bucket
        );
    }

    @Transactional
    public Map<String, Object> getLeaderboard(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new IllegalArgumentException("Match not found");
        }

        List<Ball> balls =
            ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        List<Prediction> predictions =
            predictionRepository.findByMatchId(matchId);

        // Score predictions only after six legal balls are completed.
        for (Prediction prediction : predictions) {

            if (prediction.getActualRuns() != null) {
                continue;
            }

            List<Ball> overBalls = balls.stream()
                .filter(ball ->
                    ball.getInnings() == prediction.getInnings() &&
                    ball.getOverNumber() == prediction.getOverNumber()
                ).toList();

            long legalBalls = overBalls.stream()
                .filter(Ball::isLegalDelivery)
                .count();

            if (legalBalls < 6) {
                continue;
            }

            int actualRuns = overBalls.stream()
                .mapToInt(ball -> ball.getRuns() + ball.getExtraRuns())
                .sum();

            String actualBucket = getBucket(actualRuns);

            int points;

            if (prediction.getBucket().equals(actualBucket)) {
                points = 10;
            } else if (areAdjacent(
                prediction.getBucket(), actualBucket
            )) {
                points = 3;
            } else {
                points = 0;
            }

            prediction.setActualRuns(actualRuns);
            prediction.setPoints(points);
            predictionRepository.save(prediction);
        }

        Map<Long, Map<String, Object>> leaderboard = new HashMap<>();

        for (Prediction prediction : predictions) {

            Long userId = prediction.getUser().getId();

            Map<String, Object> entry =
                leaderboard.computeIfAbsent(userId, id -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("userId", id);
                    data.put("name", prediction.getUser().getName());
                    data.put("points", 0);
                    data.put("predictions", 0);
                    return data;
                });

            entry.put(
                "points",
                (Integer) entry.get("points") + prediction.getPoints()
            );

            entry.put(
                "predictions",
                (Integer) entry.get("predictions") + 1
            );
        }

        List<Map<String, Object>> result =
            new ArrayList<>(leaderboard.values());

        result.sort((a, b) ->
            Integer.compare(
                (Integer) b.get("points"),
                (Integer) a.get("points")
            )
        );

        for (int i = 0; i < result.size(); i++) {
            result.get(i).put("rank", i + 1);
        }

        return Map.of(
            "matchId", matchId,
            "leaderboard", result
        );
    }

    private String getBucket(int runs) {
        if (runs <= 5) return "0-5";
        if (runs <= 10) return "6-10";
        return "11+";
    }

    private boolean areAdjacent(String a, String b) {
        List<String> buckets = List.of("0-5", "6-10", "11+");
        return Math.abs(buckets.indexOf(a) - buckets.indexOf(b)) == 1;
    }
}
