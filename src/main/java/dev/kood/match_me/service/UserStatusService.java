package dev.kood.match_me.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import dev.kood.match_me.repository.UserRepository;
import dev.kood.match_me.entities.OnlineStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.graphql.resolver.SubscriptionResolver;

@Service
public class UserStatusService {
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Map<Long, Long> activeUsers = new HashMap<>();
    private final SubscriptionResolver subscriptionResolver;

    @Autowired
    public UserStatusService(UserRepository userRepository, SimpMessagingTemplate messagingTemplate,
            SubscriptionResolver subscriptionResolver) {
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.subscriptionResolver = subscriptionResolver;
    }

    public void userConnected(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setOnlineStatus(OnlineStatus.ONLINE);
            user.setLastActiveTimestamp(System.currentTimeMillis());
            userRepository.save(user);
            activeUsers.put(id, user.getId());

            broadcastStatusChange(user.getId(), OnlineStatus.ONLINE);

            // Notify the subscription resolver about the status change
            subscriptionResolver.publishUserStatusChanged(user.getId(), "ONLINE");
        }
    }

    public void userDisconnected(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setOnlineStatus(OnlineStatus.OFFLINE);
            user.setLastActiveTimestamp(System.currentTimeMillis());
            userRepository.save(user);
            activeUsers.remove(id);

            broadcastStatusChange(user.getId(), OnlineStatus.OFFLINE);

            // Notify the subscription resolver about the status change
            subscriptionResolver.publishUserStatusChanged(user.getId(), "OFFLINE");
        }
    }

    private void broadcastStatusChange(Long userId, OnlineStatus status) {
        Map<String, Object> statusUpdate = new HashMap<>();
        statusUpdate.put("userId", userId);
        statusUpdate.put("status", status);
        messagingTemplate.convertAndSend("/topic/user-status", statusUpdate);
    }

    public OnlineStatus getUserStatus(Long userId) {
        if (activeUsers.containsKey(userId)) {
            return OnlineStatus.ONLINE;
        }

        User user = userRepository.findById(userId).orElse(null);
        return user != null ? user.getOnlineStatus() : OnlineStatus.OFFLINE;
    }

}
