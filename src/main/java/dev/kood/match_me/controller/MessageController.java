package dev.kood.match_me.controller;
import dev.kood.match_me.entities.Message;
import dev.kood.match_me.service.MessageService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/conversations")
public class MessageController {
    
    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    //Exposing the getMessages method from MessageService via REST API
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long conversationId) {
        List<Message> messages = messageService.getMessages(conversationId);
        return ResponseEntity.ok(messages);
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
