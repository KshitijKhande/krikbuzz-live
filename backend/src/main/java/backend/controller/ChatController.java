
package backend.controller;

import backend.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches/{id}/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(
        @PathVariable Long id,
        @RequestBody Map<String, String> request,
        Authentication authentication
    ) {
        try {
            return ResponseEntity.ok(
                chatService.sendMessage(
                    id,
                    authentication.getName(),
                    request.get("text")
                )
            );

        } catch (ChatService.ChatModerationException ex) {
            return ResponseEntity.status(422).body(
                Map.of("error", ex.getMessage())
            );

        } catch (IllegalStateException ex) {
            return ResponseEntity.status(429).body(
                Map.of("error", ex.getMessage())
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }

    @GetMapping
    public ResponseEntity<?> getMessages(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                chatService.getMessages(id)
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                Map.of("error", ex.getMessage())
            );
        }
    }
}
