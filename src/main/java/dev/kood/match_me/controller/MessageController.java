package dev.kood.match_me.controller;
import dev.kood.match_me.service.MessageService;
import dev.kood.match_me.DTO.MessageDTO;
import dev.kood.match_me.DTO.TypingDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@Controller
@CrossOrigin(origins = "*")
public class MessageController {
    
    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public MessageController(MessageService messageService, SimpMessagingTemplate messagingTemplate) {
        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/conversation/{conversationId}/messages")
    @SendTo("topic/conversation/{conversationId}/messages")
    public List<MessageDTO> getMessages(@DestinationVariable Long conversationId) {
        return messageService.getMessages(conversationId);
    }

    @MessageMapping("/conversation/{conversationId}/send")
    public void sendMessage(@DestinationVariable Long conversationId, MessageDTO messageDTO) {
        System.out.println("Controller received message" + messageDTO.getContent());
        MessageDTO newMessage = messageService.sendMessage(
            conversationId,
            messageDTO.getSenderId(),
            messageDTO.getContent()
        );

        messagingTemplate.convertAndSend("/topic/conversation/" + conversationId, newMessage);
    }

    @MessageMapping("/conversation/${conversationId}/typing")
    public void typingIndicator(@DestinationVariable Long conversationId, TypingDTO typingDTO) {
        //forwarding typing status to subscribers of this topic
        messagingTemplate.convertAndSend("/topic/conversation/" + conversationId + "/typing", typingDTO);
    }

}
