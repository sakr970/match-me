package dev.kood.match_me.service;
import dev.kood.match_me.DTO.MessageDTO;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.Message;
import dev.kood.match_me.repository.ConversationRepository;
import dev.kood.match_me.repository.MessageRepository;
import dev.kood.match_me.repository.UserRepository;
import dev.kood.match_me.entities.User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @Autowired
    public MessageService(MessageRepository messageRepository,
                          ConversationRepository conversationRepository,
                          UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    //method to send and save message
    public MessageDTO sendMessage(Long conversationId, Long senderId, String content) {
        //if statement to check that there is content in the message
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }

        //retrieving the conversation
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        
        //ensuring sender is a participant in the conversation
        if(conversation.getUser1().getId() != senderId && conversation.getUser2().getId() != senderId) {
            throw new SecurityException("User is not a participant in this conversation");
        }

        //retrieving the sender
        User sender = userRepository.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        //creating and saving the message
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setMessageContent(content);
        message.setTimestamp(LocalDateTime.now());

        //creating a dto to return
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSenderId(senderId);
        messageDTO.setContent(content);
        messageDTO.setTimestamp(LocalDateTime.now());

        messageRepository.save(message);
        return messageDTO;

    }

    //method to fetch all messages in a conversation
    public List<MessageDTO> getMessages(Long conversationId) {
        //Finding the conversation
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        List<Message> messages = messageRepository.findByConversationOrderByTimestampAsc(conversation);

        return convertToMessageDTOs(messages);
    }

    public List<MessageDTO> getMessages(Long conversationId, int page, int size) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").ascending());

        List<Message> messages = messageRepository.findByConversationOrderByTimestampAsc(conversation, pageable);
        return convertToMessageDTOs(messages);
    }

    private List<MessageDTO> convertToMessageDTOs(List<Message> messages) {
        List<MessageDTO> messageDTOList = new ArrayList<>();
        for (Message message : messages) {
            MessageDTO messageDTO = new MessageDTO();
            messageDTO.setSenderId(message.getSender().getId());
            messageDTO.setContent(message.getMessageContent());
            messageDTO.setTimestamp(message.getTimestamp());
            messageDTOList.add(messageDTO);
        }
        return messageDTOList;
    }

    //method to get count of unread messages in a specific conversation
    public int getUnreadMessageCount(Conversation conversation, User currentUser) {
        return messageRepository.countUnreadMessagesForRecipient(conversation, currentUser);
    }

    //method for getting total count of unread messages across all conversations
    public int getTotalUnreadMessageCount(User currentUser) {
        return messageRepository.countAllUnreadMessagesForUser(currentUser);
    }

    //method to mark all unread messages in a conversation as read
    public void markMessagesAsRead(Conversation conversation, User currentUser) {
        List<Message> unreadMessages = messageRepository.findByConversationAndSenderNotAndReadFalse(conversation, currentUser);
        for (Message message : unreadMessages) {
            message.setRead(true);
        }
        messageRepository.saveAll(unreadMessages);
    }
}
