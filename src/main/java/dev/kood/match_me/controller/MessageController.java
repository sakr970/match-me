package dev.kood.match_me.controller;
import dev.kood.match_me.entities.Message;
import dev.kood.match_me.service.MessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/conversations")
public class MessageController {
    
    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @MessageMapping("/conversation/{conversationId}/messages")
    @SendTo("topic/conversation/{conversationId}/messages")
    public List<Message> getMessages(@DestinationVariable Long conversationId) {
        return messageService.getMessages(conversationId);
    }

    @MessageMapping("/{conversationId}")
    @SendTo("topic/conversation/{conversationId}")
    public Message sendMessage(@DestinationVariable Long conversationId, Message message) {
        Message newMessage = messageService.sendMessage(conversationId,
            message.getSender().getId(),
             message.getMessageContent());
        
        return newMessage;
    }

}
