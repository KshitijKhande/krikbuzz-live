package backend.service;

import backend.entity.Ball;
import backend.entity.Match;
import backend.repository.BallRepository;
import backend.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BallDeliveryService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final MatchService matchService;
    private final LiveFeedService liveFeedService;

    public BallDeliveryService(
        BallRepository ballRepository,
        MatchRepository matchRepository,
        MatchService matchService,
        LiveFeedService liveFeedService) {

    this.ballRepository = ballRepository;
    this.matchRepository = matchRepository;
    this.matchService = matchService;
    this.liveFeedService = liveFeedService;
}

    @Transactional
    public synchronized Map<String, Object> simulate(Long matchId, int count) {

        if (count < 1 || count > 120) {
            throw new IllegalArgumentException(
                "Deliveries must be between 1 and 120"
            );
        }

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() ->
                new NoSuchElementException("Match not found")
            );

        List<Ball> existing =
            ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        long nextSeq = existing.isEmpty()
            ? 1
            : existing.get(existing.size() - 1).getSeq() + 1;

        int legalBalls = (int) existing.stream()
            .filter(b -> b.getInnings() == 1 && b.isLegalDelivery())
            .count();

        List<Map<String, Object>> savedDeliveries = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            Ball ball = new Ball();

            boolean extra = ThreadLocalRandom.current().nextInt(10) == 0;
            boolean legal = !extra;

            int batterRuns = 0;
            int extraRuns = 0;
            String extraType = "NONE";

            if (extra) {
                extraRuns = 1;
                extraType = ThreadLocalRandom.current().nextBoolean()
                    ? "WIDE" : "NO_BALL";
            } else {
                int[] possibleRuns = {0, 1, 1, 2, 2, 3, 4, 4, 6};
                batterRuns = possibleRuns[
                    ThreadLocalRandom.current().nextInt(possibleRuns.length)
                ];
            }

            boolean wicket = !extra &&
                ThreadLocalRandom.current().nextInt(12) == 0;

            ball.setMatch(match);
            ball.setSeq(nextSeq++);
            ball.setInnings(1);
            ball.setOverNumber((legalBalls / 6) + 1);
            ball.setBallInOver((legalBalls % 6) + 1);
            ball.setBatter(match.getTeamA() + " Batter");
            ball.setBowler(match.getTeamB() + " Bowler");
            ball.setRuns(batterRuns);
            ball.setExtraRuns(extraRuns);
            ball.setExtraType(extraType);
            ball.setWicket(wicket);
            ball.setLegalDelivery(legal);

            Ball saved = ballRepository.save(ball);

            savedDeliveries.add(Map.of(
                "seq", saved.getSeq(),
                "over", saved.getOverNumber(),
                "ball", saved.getBallInOver(),
                "runs", saved.getRuns(),
                "extraRuns", saved.getExtraRuns(),
                "extraType", saved.getExtraType(),
                "wicket", saved.isWicket(),
                "legalDelivery", saved.isLegalDelivery(),
                "batter", saved.getBatter(),
                "bowler", saved.getBowler()
            ));

            if (legal) {
                legalBalls++;
            }
        }

       List<Map<String, Object>> liveEvents = new ArrayList<>();

for (Map<String, Object> delivery : savedDeliveries) {
    Map<String, Object> event = new LinkedHashMap<>(delivery);
    event.put("type", "ball");
    liveEvents.add(event);
}

// Broadcast only after the database transaction commits.
TransactionSynchronizationManager.registerSynchronization(
    new TransactionSynchronization() {
        @Override
        public void afterCommit() {
            for (Map<String, Object> event : liveEvents) {
                liveFeedService.publish(matchId, event);
            }
        }
    }
);

return Map.of(
    "message", "Deliveries simulated successfully",
    "deliveries", savedDeliveries,
    "scorecard", matchService.buildScorecard(match)
);
    }
}