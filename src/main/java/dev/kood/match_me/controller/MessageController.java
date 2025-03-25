package dev.kood.match_me.controller;
import dev.kood.match_me.entities.Message;
import dev.kood.match_me.service.MessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@Controller
@CrossOrigin(origins = "*")
public class MessageController {
    
    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @MessageMapping("/conversation/{conversationId}/messages")
    @SendTo("topic/conversation/{conversationId}/messages")
    @CrossOrigin(origins = "*")
    public List<Message> getMessages(@DestinationVariable Long conversationId) {
        return messageService.getMessages(conversationId);
    }

    @MessageMapping("/{conversationId}")
    @SendTo("topic/conversation/{conversationId}")
    @CrossOrigin(origins = "*")
    public Message sendMessage(@DestinationVariable Long conversationId, Message message) {
        Message newMessage = messageService.sendMessage(conversationId,
            message.getSender().getId(),
             message.getMessageContent());
        
        return newMessage;
    }

}
