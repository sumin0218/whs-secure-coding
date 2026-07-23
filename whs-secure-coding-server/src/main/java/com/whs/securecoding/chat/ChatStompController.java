package com.whs.securecoding.chat;

import com.whs.securecoding.chat.dto.ChatErrorResponse;
import com.whs.securecoding.chat.dto.ChatMessageResponse;
import com.whs.securecoding.chat.dto.SendMessageRequest;
import java.security.Principal;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatStompController {

    private static final int MAX_CONTENT_LENGTH = 2000;

    private final ChatRoomService chatRoomService;
    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatStompController(ChatRoomService chatRoomService,
                               ChatMessageRepository chatMessageRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.chatRoomService = chatRoomService;
        this.chatMessageRepository = chatMessageRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/rooms/{roomId}/send")
    public void send(@DestinationVariable Long roomId, Principal principal, SendMessageRequest request) {
        Long userId = Long.valueOf(principal.getName());

        if (!chatRoomService.canAccess(userId, roomId)) {
            sendError(principal, "이 채팅방에 메시지를 보낼 권한이 없습니다");
            return;
        }
        String content = request.content() == null ? "" : request.content().trim();
        if (content.isEmpty() || content.length() > MAX_CONTENT_LENGTH) {
            sendError(principal, "메시지 내용이 비어있거나 너무 깁니다");
            return;
        }

        ChatMessage saved = chatMessageRepository.save(
                ChatMessage.builder().roomId(roomId).senderId(userId).content(content).build());

        ChatMessageResponse response = new ChatMessageResponse(
                saved.getId(), saved.getRoomId(), saved.getSenderId(), saved.getContent(), saved.getSentAt());
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId, response);
    }

    private void sendError(Principal principal, String message) {
        messagingTemplate.convertAndSendToUser(principal.getName(), "/queue/errors", new ChatErrorResponse(message));
    }
}
