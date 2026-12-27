package backend.service;

import backend.entity.Ball;
import backend.repository.BallRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LiveFeedService {

    private final BallRepository ballRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<Long, Set<Client>> clients = new ConcurrentHashMap<>();
    private final Map<Long, Object> matchLocks = new ConcurrentHashMap<>();

    public LiveFeedService(BallRepository ballRepository) {
    this.ballRepository = ballRepository;
}

    private static class Client {
        WebSocketSession session;
        long lastSeq;

        Client(WebSocketSession session, long lastSeq) {
            this.session = session;
            this.lastSeq = lastSeq;
        }
    }

    public void subscribe(
            Long matchId,
            Long since,
            WebSocketSession session) throws IOException {

        Object lock = matchLocks.computeIfAbsent(
            matchId, id -> new Object()
        );

        synchronized (lock) {

            Client client = new Client(session, since);

            clients.computeIfAbsent(
                matchId, id -> ConcurrentHashMap.newKeySet()
            ).add(client);

            // Replay every saved delivery after the client's last sequence.
            List<Ball> missed =
                ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                    matchId, since
                );

            for (Ball ball : missed) {
                sendBall(client, ball);
            }
        }
    }

    public void publish(Long matchId, Map<String, Object> event) {

        Object lock = matchLocks.computeIfAbsent(
            matchId, id -> new Object()
        );

        synchronized (lock) {

            Set<Client> matchClients = clients.get(matchId);

            if (matchClients == null) {
                return;
            }

            long seq = ((Number) event.get("seq")).longValue();

            for (Client client : new ArrayList<>(matchClients)) {
                try {
                    if (client.session.isOpen() && seq > client.lastSeq) {
                        client.session.sendMessage(
                            new TextMessage(
                                objectMapper.writeValueAsString(event)
                            )
                        );
                        client.lastSeq = seq;
                    }
                } catch (Exception ex) {
                    matchClients.remove(client);
                    try {
                        client.session.close();
                    } catch (IOException ignored) {
                        // Session is already unavailable.
                    }
                }
            }
        }
    }

    private void sendBall(Client client, Ball ball) throws IOException {

        Map<String, Object> event = new LinkedHashMap<>();

        event.put("type", "ball");
        event.put("seq", ball.getSeq());
        event.put("innings", ball.getInnings());
        event.put("over", ball.getOverNumber());
        event.put("ball", ball.getBallInOver());
        event.put("batter", ball.getBatter());
        event.put("bowler", ball.getBowler());
        event.put("runs", ball.getRuns());
        event.put("extraRuns", ball.getExtraRuns());
        event.put("extraType", ball.getExtraType());
        event.put("wicket", ball.isWicket());
        event.put("legalDelivery", ball.isLegalDelivery());

        client.session.sendMessage(
            new TextMessage(objectMapper.writeValueAsString(event))
        );

        client.lastSeq = ball.getSeq();
    }

    public void unsubscribe(WebSocketSession session) {

        for (Set<Client> matchClients : clients.values()) {
            matchClients.removeIf(
                client -> client.session.getId().equals(session.getId())
            );
        }
    }
}