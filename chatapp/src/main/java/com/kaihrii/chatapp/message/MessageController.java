package com.kaihrii.chatapp.message;

import com.kaihrii.chatapp.message.dto.MessageResponse;
import com.kaihrii.chatapp.message.dto.SendMessageRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // Send a message
    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication) {

        String senderUsername = authentication.getName();

        MessageResponse response = messageService.sendMessage(
                senderUsername,
                request.getReceiver(),
                request.getContent()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Retrieve message history
    @GetMapping("/history")
    public ResponseEntity<List<MessageResponse>> getHistory(
            @RequestParam("with") String otherUsername,
            Authentication authentication) {

        String currentUsername = authentication.getName();

        List<MessageResponse> messages =
                messageService.getMessageHistory(
                        currentUsername,
                        otherUsername
                );

        return ResponseEntity.ok(messages);
    }
}