package backend.service;

import backend.repository.MatchRepository;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Component
public class LiveWebSocketHandler extends TextWebSocketHandler {

    private final LiveFeedService liveFeedService;
    private final MatchRepository matchRepository;

    public LiveWebSocketHandler(
            LiveFeedService liveFeedService,
            MatchRepository matchRepository) {
        this.liveFeedService = liveFeedService;
        this.matchRepository = matchRepository;
    }

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session) throws Exception {

        URI uri = session.getUri();

        if (uri == null || uri.getQuery() == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        Map<String, String> params = new HashMap<>();

        for (String part : uri.getQuery().split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2) {
                params.put(pair[0], pair[1]);
            }
        }

        try {
            Long matchId = Long.parseLong(params.get("matchId"));
            Long since = Long.parseLong(
                params.getOrDefault("since", "0")
            );

            if (since < 0 || !matchRepository.existsById(matchId)) {
                session.close(CloseStatus.BAD_DATA);
                return;
            }

            liveFeedService.subscribe(matchId, since, session);

        } catch (Exception ex) {
            session.close(CloseStatus.BAD_DATA);
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {
        liveFeedService.unsubscribe(session);
    }
}
