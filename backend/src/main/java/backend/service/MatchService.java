
package backend.service;

import backend.entity.Ball;
import backend.entity.Match;
import backend.repository.BallRepository;
import backend.repository.MatchRepository;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;

    public MatchService(MatchRepository matchRepository,
                        BallRepository ballRepository) {
        this.matchRepository = matchRepository;
        this.ballRepository = ballRepository;
    }

    public List<Map<String, Object>> getAllMatches() {
        return matchRepository.findAll().stream()
            .map(this::buildScorecard)
            .collect(Collectors.toList());
    }

    public Map<String, Object> getMatchBalls(Long matchId, Long since) {

        if (!matchRepository.existsById(matchId)) {
            throw new NoSuchElementException("Match not found");
        }

        List<Ball> balls =
            ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                matchId, since
            );

        List<Map<String, Object>> result = balls.stream()
            .map(this::ballToMap)
            .collect(Collectors.toList());

        return Map.of("balls", result);
    }

    public Map<String, Object> buildScorecard(Match match) {

        List<Ball> balls =
            ballRepository.findByMatchIdOrderBySeqAsc(match.getId());

        Map<Integer, List<Ball>> inningsMap = balls.stream()
            .collect(Collectors.groupingBy(
                Ball::getInnings,
                TreeMap::new,
                Collectors.toList()
            ));

        List<Map<String, Object>> inningsScores = new ArrayList<>();

        for (Map.Entry<Integer, List<Ball>> entry :
                inningsMap.entrySet()) {

            int runs = 0;
            int wickets = 0;
            int legalBalls = 0;

            for (Ball ball : entry.getValue()) {
                runs += ball.getRuns() + ball.getExtraRuns();

                if (ball.isWicket()) {
                    wickets++;
                }

                if (ball.isLegalDelivery()) {
                    legalBalls++;
                }
            }

            double overs = legalBalls / 6 + (legalBalls % 6) / 10.0;
            double runRate = legalBalls == 0 ? 0 :
                (runs * 6.0) / legalBalls;

            Map<String, Object> score = new LinkedHashMap<>();
            score.put("innings", entry.getKey());
            score.put("runs", runs);
            score.put("wickets", wickets);
            score.put("legalBalls", legalBalls);
            score.put("totalDeliveries", entry.getValue().size());
            score.put("overs", String.format(
                Locale.US, "%d.%d", legalBalls / 6, legalBalls % 6
            ));
            score.put("runRate", Math.round(runRate * 100.0) / 100.0);

            inningsScores.add(score);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", match.getId());
        response.put("teamA", match.getTeamA());
        response.put("teamB", match.getTeamB());
        response.put("status", match.getStatus());
        response.put("totalOvers", match.getTotalOvers());
        response.put("innings", inningsScores);

        return response;
    }

    private Map<String, Object> ballToMap(Ball ball) {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("seq", ball.getSeq());
        map.put("innings", ball.getInnings());
        map.put("over", ball.getOverNumber());
        map.put("ball", ball.getBallInOver());
        map.put("batter", ball.getBatter());
        map.put("bowler", ball.getBowler());
        map.put("runs", ball.getRuns());
        map.put("extraRuns", ball.getExtraRuns());
        map.put("extraType", ball.getExtraType());
        map.put("wicket", ball.isWicket());
        map.put("legalDelivery", ball.isLegalDelivery());

        return map;
    }
}

