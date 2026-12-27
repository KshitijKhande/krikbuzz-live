
package backend.controller;

import backend.entity.Match;
import backend.repository.MatchRepository;
import backend.service.MatchService;
import backend.service.BallDeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;
    private final MatchRepository matchRepository;
    private final BallDeliveryService ballDeliveryService;

   public MatchController(
        MatchService matchService,
        MatchRepository matchRepository,
        BallDeliveryService ballDeliveryService) {

    this.matchService = matchService;
    this.matchRepository = matchRepository;
    this.ballDeliveryService = ballDeliveryService;
}

    @GetMapping
    public List<Map<String, Object>> getMatches() {
        return matchService.getAllMatches();
    }

    @GetMapping("/{id}/balls")
    public ResponseEntity<?> getBalls(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") Long since) {

        try {
            return ResponseEntity.ok(
                matchService.getMatchBalls(id, since)
            );
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(404)
                .body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{id}/simulate")
public ResponseEntity<?> simulate(
        @PathVariable Long id,
        @RequestBody Map<String, Integer> request) {

    try {
        int deliveries = request.getOrDefault("deliveries", 6);

        return ResponseEntity.ok(
            ballDeliveryService.simulate(id, deliveries)
        );

    } catch (NoSuchElementException ex) {
        return ResponseEntity.status(404)
            .body(Map.of("error", ex.getMessage()));

    } catch (IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
            .body(Map.of("error", ex.getMessage()));
    }
}
}
