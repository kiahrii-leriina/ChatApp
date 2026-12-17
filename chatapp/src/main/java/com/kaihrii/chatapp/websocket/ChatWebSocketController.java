package com.kaihrii.chatapp.websocket;

import com.kaihrii.chatapp.message.MessageService;
import com.kaihrii.chatapp.message.dto.MessageResponse;
import com.kaihrii.chatapp.message.dto.SendMessageRequest;

import jakarta.validation.Valid;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(
            MessageService messageService,
            SimpMessagingTemplate messagingTemplate) {

        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Valid @Payload SendMessageRequest request,
            Principal principal) {

        if (principal == null) {
            throw new IllegalStateException(
                    "WebSocket authentication required"
            );
        }

        String senderUsername = principal.getName();

        // Save message in MySQL
        MessageResponse savedMessage = messageService.sendMessage(
                senderUsername,
                request.getReceiver(),
                request.getContent()
        );

        // Deliver message to receiver
        messagingTemplate.convertAndSendToUser(
                request.getReceiver(),
                "/queue/messages",
                savedMessage
        );

        // Also deliver a copy to sender
        if (!senderUsername.equals(request.getReceiver())) {

            messagingTemplate.convertAndSendToUser(
                    senderUsername,
                    "/queue/messages",
                    savedMessage
            );
        }
    }
}
