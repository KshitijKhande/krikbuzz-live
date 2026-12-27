
package backend.controller;

import backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String password = body.get("password");
            String name = body.get("name");

            if (email == null || password == null || name == null ||
                email.isBlank() || password.length() < 8 || name.isBlank()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Provide name, valid email and password of at least 8 characters"));
            }

            return ResponseEntity.ok(
                authService.signup(email.trim().toLowerCase(), password, name.trim())
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String password = body.get("password");

            if (email == null || password == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email and password are required"));
            }

            return ResponseEntity.ok(
                authService.login(email.trim().toLowerCase(), password)
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(401)
                .body(Map.of("error", ex.getMessage()));
        }
    }

        @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return Map.of(
            "email", authentication.getName(),
            "role", authentication.getAuthorities()
                .iterator().next().getAuthority()
        );
    }
}
