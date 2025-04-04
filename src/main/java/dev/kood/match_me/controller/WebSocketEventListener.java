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

    @EventListener
    public void handleWebSocketConnectListener (SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String token = headerAccessor.getFirstNativeHeader("Authorization");
        System.out.println("Token value: " + token);

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.extractUserId(token);
                userStatusService.userConnected(userId);
                System.out.println("User " + userId + " given to userStatus.userCOnnected");
            }
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener (SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String token = headerAccessor.getFirstNativeHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.extractUserId(token);
                userStatusService.userDisconnected(userId);
            }
        }
    }
    
}
