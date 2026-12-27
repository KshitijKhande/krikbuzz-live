
package backend.service;

import backend.entity.*;
import backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final ChatMessageRepository chatRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    private final Map<Long, Deque<LocalDateTime>> rateLimits =
        new ConcurrentHashMap<>();

    private static final Set<String> BLOCKED_WORDS =
        Set.of("badword1", "badword2", "abusiveword");

    public ChatService(
        ChatMessageRepository chatRepository,
        MatchRepository matchRepository,
        UserRepository userRepository
    ) {
        this.chatRepository = chatRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Map<String, Object> sendMessage(
        Long matchId, String email, String text
    ) {

        if (text == null || text.trim().isEmpty() || text.length() > 500) {
            throw new IllegalArgumentException(
                "Message must contain 1 to 500 characters"
            );
        }

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() ->
                new IllegalArgumentException("Match not found"));

        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new IllegalArgumentException("User not found"));

        String normalized = text.toLowerCase(Locale.ROOT);

        for (String word : BLOCKED_WORDS) {
            if (normalized.contains(word)) {
                throw new ChatModerationException(
                    "Your message was blocked by chat moderation."
                );
            }
        }

        LocalDateTime now = LocalDateTime.now();

        Deque<LocalDateTime> timestamps =
            rateLimits.computeIfAbsent(
                user.getId(), id -> new ArrayDeque<>()
            );

        synchronized (timestamps) {
            while (!timestamps.isEmpty() &&
                timestamps.peekFirst().isBefore(now.minusSeconds(10))) {
                timestamps.removeFirst();
            }

            if (timestamps.size() >= 5) {
                throw new IllegalStateException(
                    "Chat limit reached. Try again shortly."
                );
            }

            timestamps.addLast(now);
        }

        ChatMessage message = new ChatMessage();
        message.setMatch(match);
        message.setUser(user);
        message.setMessage(text.trim());

        chatRepository.save(message);

        return Map.of(
            "id", message.getId(),
            "matchId", matchId,
            "user", user.getName(),
            "message", message.getMessage(),
            "createdAt", message.getCreatedAt()
        );
    }

    public List<Map<String, Object>> getMessages(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new IllegalArgumentException("Match not found");
        }

        List<ChatMessage> messages =
            chatRepository.findTop50ByMatchIdOrderByCreatedAtDesc(matchId);

        List<Map<String, Object>> result = new ArrayList<>();

        for (ChatMessage message : messages) {
            result.add(Map.of(
                "id", message.getId(),
                "user", message.getUser().getName(),
                "message", message.getMessage(),
                "createdAt", message.getCreatedAt()
            ));
        }

        Collections.reverse(result);
        return result;
    }

    public static class ChatModerationException
            extends RuntimeException {
        public ChatModerationException(String message) {
            super(message);
        }
    }
}
