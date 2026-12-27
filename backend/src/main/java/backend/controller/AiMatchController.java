
package backend.controller;

import backend.service.AiMatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches/{id}")
public class AiMatchController {

    private final AiMatchService aiMatchService;

    public AiMatchController(AiMatchService aiMatchService) {
        this.aiMatchService = aiMatchService;
    }

    @GetMapping("/commentary")
    public ResponseEntity<?> commentary(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                aiMatchService.getCommentary(id)
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(
        @PathVariable Long id,
        @RequestBody Map<String, String> request
    ) {
        try {
            return ResponseEntity.ok(
                aiMatchService.askMatch(id, request.get("question"))
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }
}
