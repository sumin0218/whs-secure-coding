package com.whs.securecoding.chat;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private final ChatRoomService chatRoomService;

    public StompAuthChannelInterceptor(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (accessor.getCommand() == StompCommand.CONNECT) {
            // JwtHandshakeInterceptor already rejected invalid/missing tokens with an
            // HTTP 401 before the WebSocket upgrade completed, so the attribute is trusted here.
            Object userId = accessor.getSessionAttributes() != null
                    ? accessor.getSessionAttributes().get(JwtHandshakeInterceptor.USER_ID_ATTRIBUTE)
                    : null;
            if (userId == null) {
                throw new MessagingException("인증되지 않은 연결입니다");
            }
            accessor.setUser(new StompPrincipal(userId.toString()));
        } else if (accessor.getCommand() == StompCommand.SUBSCRIBE) {
            Long userId = requireUserId(accessor);
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith("/topic/rooms/")) {
                Long roomId = parseRoomId(destination);
                if (roomId == null || !chatRoomService.canAccess(userId, roomId)) {
                    throw new MessagingException("이 채팅방을 구독할 권한이 없습니다");
                }
            }
        }
        return message;
    }

    private Long requireUserId(StompHeaderAccessor accessor) {
        if (accessor.getUser() == null) {
            throw new MessagingException("인증이 필요합니다");
        }
        return Long.valueOf(accessor.getUser().getName());
    }

    private Long parseRoomId(String destination) {
        if (destination == null) {
            return null;
        }
        String prefix = "/topic/rooms/";
        if (!destination.startsWith(prefix)) {
            return null;
        }
        try {
            return Long.valueOf(destination.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
