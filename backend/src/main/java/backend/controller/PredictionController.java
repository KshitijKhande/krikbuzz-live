
package backend.controller;

import backend.service.PredictionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/{id}/predictions")
    public ResponseEntity<?> submitPrediction(
        @PathVariable Long id,
        @RequestBody Map<String, Object> request,
        Authentication authentication
    ) {
        try {
            Map<String, Object> result =
                predictionService.submitPrediction(
                    id,
                    authentication.getName(),
                    Integer.parseInt(request.get("innings").toString()),
                    Integer.parseInt(request.get("over").toString()),
                    request.get("bucket").toString()
                );

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }

    @GetMapping("/{id}/leaderboard")
    public ResponseEntity<?> leaderboard(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                predictionService.getLeaderboard(id)
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }
}
