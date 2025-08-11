package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.web.reactive.socket.WebSocketSession;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class SessionManager {
    private final Map<Short, UserSession> sessions;

    public boolean containsSession(short playerId) {
        return sessions.containsKey(playerId);
    }

    public void addSession(short playerId, WebSocketSession session) {
        sessions.put(playerId, new UserSession(session));
    }

    public void removeSession(short userId) {
        UserSession userSession = sessions.remove(userId);
        if (userSession != null) {
            userSession.close();
        }
    }

    public void sendMessageToUser(short userId, Supplier<ByteBuffer> message) {
        final var userSession = sessions.get(userId);
        if (userSession != null) {
            userSession.send(message);
        }
    }

    public void broadcastMessage(Set<Short> userIds, Supplier<ByteBuffer> message) {
        userIds.forEach(userId -> sendMessageToUser(userId, message));
    }

    public void broadcastMessageToAll(Supplier<ByteBuffer> message) {
        sessions.keySet().forEach(userId -> sendMessageToUser(userId, message));
    }
}