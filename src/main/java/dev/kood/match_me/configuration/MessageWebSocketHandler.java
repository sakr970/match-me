// package dev.kood.match_me.configuration;
// import org.slf4j.LoggerFactory;
// import org.slf4j.Logger;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.lang.NonNull;
// import org.springframework.stereotype.Component;
// import org.springframework.web.socket.CloseStatus;
// import org.springframework.web.socket.TextMessage;
// import org.springframework.web.socket.WebSocketSession;
// import org.springframework.web.socket.handler.TextWebSocketHandler;
// import java.util.List;
// import java.util.ArrayList;

// @Component
// public class MessageWebSocketHandler extends TextWebSocketHandler {

//     @Autowired
//     private JwtUtil jwtUtil;
    
//     private static final Logger logger = LoggerFactory.getLogger(MessageWebSocketHandler.class);

//     //List of connected websocket sessions/ connected users
//     private List<WebSocketSession> sessions = new ArrayList<>();

//     // called when a new WebSocket connection is established
//     @Override
//     public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
//         String token = extractToken(session);

//         if (token != null && jwtUtil.validateToken(token)) {
//             sessions.add(session);
//             logger.info("Websocket connection established: " + session.getId());
//         } else {
//             session.close(CloseStatus.POLICY_VIOLATION);
//             logger.warn("Unauthorized websocket connection attempt");
            
//         }
        
//     }

//     private String extractToken(WebSocketSession session) {
//         @SuppressWarnings("null")
//         String query = session.getUri().getQuery();
//         if (query != null && query.startsWith("token=")) {
//             return query.substring(6);
//         }
//         return null;
//     }

//     @Override
//     public void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
//         for (WebSocketSession s : sessions) {
//             //broadcasting received message to all connected users
//             if (s.isOpen() && !s.getId().equals(session.getId())) {
//                 s.sendMessage(new TextMessage(message.getPayload()));
//             }
//         }
//     }

//     @Override
//     public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) throws Exception {
//         // called when a websocket connection is closed
//         sessions.remove(session);
//         logger.info("Websocket connection closed: " + session.getId() + " with status: " + status);
//     }
// }
