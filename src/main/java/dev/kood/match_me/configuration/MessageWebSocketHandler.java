package dev.kood.match_me.configuration;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

public class MessageWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageWebSocketHandler.class);

    @Override
    public void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
        try {
            // logging the incoming message
            logger.info("Received message: " + message.getPayload());

            TextMessage response = new TextMessage("Message received: " + message.getPayload());
            session.sendMessage(response);
            logger.info("Response sent successfully");
        } catch (Exception e) {
            logger.error("Error handling message: " + e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        // called when a new WebSocket connection is established
        logger.info("Websocket connection established: " + session.getId());
    }

    
    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) throws Exception {
        // called when a websocket connection is closed
        logger.info("Websocket connection closed: " + session.getId() + " with status: " + status);
    }
}
