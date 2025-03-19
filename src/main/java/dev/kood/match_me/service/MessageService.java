package dev.kood.match_me.service;
import org.springframework.stereotype.Service;
import dev.kood.match_me.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import dev.kood.match_me.entities.Message;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    @Autowired
    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    //create a message
    public Message createMessage(Message message) { 
        Message newMessage = new Message();

        newMessage.setMessageContent(message.getMessageContent());
        newMessage.setMessageTime(message.getMessageTime());
        newMessage.setSender(message.getSender());

        return messageRepository.save(newMessage);
    }
}
