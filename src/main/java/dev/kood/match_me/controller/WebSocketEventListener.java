package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.service.UserStatusService;

@Component
public class WebSocketEventListener {
    private final UserStatusService userStatusService;
    private final JwtUtil jwtUtil;

    @Autowired
    public WebSocketEventListener(UserStatusService userStatusService, JwtUtil jwtUtil) {
        this.userStatusService = userStatusService;
        this.jwtUtil = jwtUtil;
    }

    @SuppressWarnings("null") //ignore the null pointer accessor warnings here 
    @EventListener
    public void handleWebSocketConnectListener (SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String token = headerAccessor.getFirstNativeHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.extractUserId(token);
                headerAccessor.getSessionAttributes().put("userId", userId);
                userStatusService.userConnected(userId);
            }
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener (SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        @SuppressWarnings("null")
        Long userId = (Long) headerAccessor.getSessionAttributes().get("userId");


        if (userId != null) {
            userStatusService.userDisconnected(userId);
        }
    }
    
}
