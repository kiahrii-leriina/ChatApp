package com.kaihrii.chatapp.message;

import com.kaihrii.chatapp.message.dto.MessageResponse;
import com.kaihrii.chatapp.user.User;
import com.kaihrii.chatapp.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageService {

    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageService(
            ChatMessageRepository messageRepository,
            UserRepository userRepository) {

        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    // Generate the same conversation ID for two users
    private String generateConversationId(Long user1, Long user2) {

        long first = Math.min(user1, user2);
        long second = Math.max(user1, user2);

        return first + "_" + second;
    }

    // Save a new message in MySQL
    @Transactional
    public MessageResponse sendMessage(
            String senderUsername,
            String receiverUsername,
            String content) {

        User sender = userRepository
                .findByUsername(senderUsername)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Sender not found"
                        ));

        User receiver = userRepository
                .findByUsername(receiverUsername)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Receiver not found"
                        ));

        // Validate message content
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message cannot be empty"
            );
        }

        if (content.length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message cannot exceed 1000 characters"
            );
        }

        String conversationId = generateConversationId(
                sender.getId(),
                receiver.getId()
        );

        ChatMessage message = new ChatMessage();

        message.setSender(sender);
        message.setReceiver(receiver);
        message.setConversationId(conversationId);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());

        ChatMessage savedMessage =
                messageRepository.save(message);

        return convertToResponse(savedMessage);
    }

    // Retrieve conversation history
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessageHistory(
            String currentUsername,
            String otherUsername) {

        User currentUser = userRepository
                .findByUsername(currentUsername)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Current user not found"
                        ));

        User otherUser = userRepository
                .findByUsername(otherUsername)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Other user not found"
                        ));

        String conversationId = generateConversationId(
                currentUser.getId(),
                otherUser.getId()
        );

        List<ChatMessage> messages =
                messageRepository
                        .findByConversationIdOrderBySentAtAsc(
                                conversationId
                        );

        return messages.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Convert database entity into API response DTO
    private MessageResponse convertToResponse(ChatMessage message) {

        MessageResponse response = new MessageResponse();

        response.setId(message.getId());
        response.setSender(message.getSender().getUsername());
        response.setReceiver(message.getReceiver().getUsername());
        response.setContent(message.getContent());
        response.setSentAt(message.getSentAt());

        return response;
    }
}