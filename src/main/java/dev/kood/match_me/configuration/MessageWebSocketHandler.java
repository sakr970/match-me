package dev.kood.match_me.configuration;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.List;
import java.util.ArrayList;

public class MessageWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageWebSocketHandler.class);

    //List of connected websocket sessions/ connected users
    private List<WebSocketSession> sessions = new ArrayList<>();

    // called when a new WebSocket connection is established
    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        sessions.add(session);
        logger.info("Websocket connection established: " + session.getId());
    }

    @Override
    public void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
        for (WebSocketSession s : sessions) {
            //broadcasring received message to all connected users
            if (s.isOpen() && !s.getId().equals(session.getId())) {
                s.sendMessage(new TextMessage(message.getPayload()));
            }
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) throws Exception {
        // called when a websocket connection is closed
        sessions.remove(session);
        logger.info("Websocket connection closed: " + session.getId() + " with status: " + status);
    }
}
