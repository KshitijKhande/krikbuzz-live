
package backend.service;

import backend.entity.Ball;
import backend.entity.Match;
import backend.repository.BallRepository;
import backend.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiMatchService {

    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;

    public AiMatchService(
        MatchRepository matchRepository,
        BallRepository ballRepository
    ) {
        this.matchRepository = matchRepository;
        this.ballRepository = ballRepository;
    }

    public Map<String, Object> getCommentary(Long matchId) {

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() ->
                new IllegalArgumentException("Match not found"));

        List<Ball> balls =
            ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        if (balls.isEmpty()) {
            return Map.of(
                "matchId", matchId,
                "commentary",
                "The " + match.getTeamA() + " vs " +
                match.getTeamB() +
                " match is ready. Commentary will begin after the first delivery."
            );
        }

        Ball ball = balls.get(balls.size() - 1);

        String commentary;
        String batter = ball.getBatter();

        if (ball.isWicket()) {
            commentary = "OUT! " + batter +
                " is dismissed! A wicket for " +
                match.getTeamB() + ".";
        } else if ("WIDE".equals(ball.getExtraType())) {
            commentary = "Wide delivery! " +
                ball.getExtraRuns() + " extra run(s).";
        } else if ("NO_BALL".equals(ball.getExtraType())) {
            commentary = "No ball! " +
                ball.getExtraRuns() + " extra run(s).";
        } else if (ball.getRuns() == 6) {
            commentary = "SIX! Excellent hitting by " +
                batter + " for " + match.getTeamA() + "!";
        } else if (ball.getRuns() == 4) {
            commentary = "FOUR! " + batter +
                " finds the boundary for " + match.getTeamA() + "!";
        } else if (ball.getRuns() == 0) {
            commentary = "Dot ball! " + match.getTeamB() +
                " keeps things tight.";
        } else {
            commentary = ball.getRuns() +
                " run(s) scored by " + batter +
                " for " + match.getTeamA() + ".";
        }

        return Map.of(
            "matchId", matchId,
            "teams", match.getTeamA() + " vs " + match.getTeamB(),
            "seq", ball.getSeq(),
            "commentary", commentary
        );
    }

    public Map<String, Object> askMatch(
        Long matchId, String question
    ) {

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() ->
                new IllegalArgumentException("Match not found"));

        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a question");
        }

        List<Ball> balls =
            ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        if (balls.isEmpty()) {
            return Map.of(
                "answer",
                "There is no recorded ball data for this match yet."
            );
        }

        Map<Integer, Integer> inningsRuns = new HashMap<>();
        Map<Integer, Integer> inningsWickets = new HashMap<>();
        Map<Integer, Integer> inningsLegalBalls = new HashMap<>();

        for (Ball ball : balls) {

            int innings = ball.getInnings();

            inningsRuns.merge(
                innings, ball.getRuns() + ball.getExtraRuns(), Integer::sum
            );

            if (ball.isWicket()) {
                inningsWickets.merge(innings, 1, Integer::sum);
            }

            if (ball.isLegalDelivery()) {
                inningsLegalBalls.merge(innings, 1, Integer::sum);
            }
        }

        int runs = inningsRuns.values().stream().mapToInt(Integer::intValue).sum();
        int wickets = inningsWickets.values().stream().mapToInt(Integer::intValue).sum();
        int legalBalls = inningsLegalBalls.values().stream().mapToInt(Integer::intValue).sum();

        String q = question.toLowerCase(Locale.ROOT);
        String answer;

        if (q.contains("team") || q.contains("playing")) {
            answer = match.getTeamA() + " are playing against " +
                match.getTeamB() + ".";
        } else if (q.contains("score") || q.contains("run")) {
            answer = "Recorded match total for " +
                match.getTeamA() + " vs " + match.getTeamB() +
                ": " + runs + " runs and " + wickets + " wickets.";
        } else if (q.contains("wicket")) {
            answer = "A total of " + wickets +
                " wickets have been recorded.";
        } else if (q.contains("over") || q.contains("ball")) {
            answer = "A total of " + legalBalls +
                " legal deliveries have been recorded, equivalent to " +
                (legalBalls / 6) + "." + (legalBalls % 6) + " overs.";
        } else if (q.contains("rate")) {
            double rate = legalBalls == 0 ? 0 :
                (runs * 6.0 / legalBalls);

            answer = String.format(
                Locale.US,
                "The recorded run rate is %.2f runs per over.",
                rate
            );
        } else if (q.contains("innings")) {
            answer = "Recorded innings scores: " +
                inningsRuns.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> "Innings " + e.getKey() +
                        ": " + e.getValue() + " runs")
                    .collect(Collectors.joining(", "));
        } else {
            answer = "I can answer questions about the recorded " +
                "score, runs, wickets, overs, run rate, innings and teams. " +
                "I don't have enough stored data to answer that question.";
        }

        return Map.of("answer", answer);
    }
}
