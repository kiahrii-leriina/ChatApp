package com.kaihrii.chatapp.websocket;

import com.kaihrii.chatapp.security.JwtService;
import com.kaihrii.chatapp.user.UserService;

import io.jsonwebtoken.JwtException;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserService userService;

    public WebSocketAuthInterceptor(
            JwtService jwtService,
            UserService userService) {

        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            throw new MessagingException("Invalid STOMP message");
        }

        StompCommand command = accessor.getCommand();

        if (StompCommand.CONNECT.equals(command)) {

            String authHeader = accessor.getFirstNativeHeader(
                    "Authorization"
            );

            if (authHeader == null ||
                    !authHeader.startsWith("Bearer ")) {

                throw new MessagingException(
                        "Missing WebSocket authentication token"
                );
            }

            String token = authHeader.substring(7);

            try {

                String username = jwtService.extractUsername(token);

                if (username == null || username.isBlank()) {
                    throw new MessagingException(
                            "Invalid authentication token"
                    );
                }

                UserDetails userDetails =
                        userService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                accessor.setUser(authentication);

            } catch (JwtException | IllegalArgumentException ex) {

                throw new MessagingException(
                        "Invalid or expired authentication token",
                        ex
                );
            }
        }

        if (StompCommand.SEND.equals(command) ||
                StompCommand.SUBSCRIBE.equals(command)) {

            if (accessor.getUser() == null) {
                throw new MessagingException(
                        "WebSocket authentication required"
                );
            }

            String destination = accessor.getDestination();

            if (StompCommand.SEND.equals(command)) {

                if (!"/app/chat.send".equals(destination)) {
                    throw new MessagingException(
                            "Sending to this destination is not allowed"
                    );
                }
            }

            if (StompCommand.SUBSCRIBE.equals(command)) {

                if (!"/user/queue/messages".equals(destination)) {
                    throw new MessagingException(
                            "Subscription to this destination is not allowed"
                    );
                }
            }
        }

        return message;
    }
}