package com.whs.securecoding.chat;

import com.whs.securecoding.chat.dto.ChatMessageResponse;
import com.whs.securecoding.chat.dto.ChatRoomResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatRoomService chatRoomService;
    private final ChatMessageRepository chatMessageRepository;

    public ChatController(ChatRoomService chatRoomService, ChatMessageRepository chatMessageRepository) {
        this.chatRoomService = chatRoomService;
        this.chatMessageRepository = chatMessageRepository;
    }

    @GetMapping("/rooms")
    public List<ChatRoomResponse> myRooms(@AuthenticationPrincipal Long userId) {
        return chatRoomService.listMyRooms(userId);
    }

    @PostMapping("/rooms/direct/{peerId}")
    public ChatRoomResponse createOrGetDirectRoom(@AuthenticationPrincipal Long userId, @PathVariable Long peerId) {
        return chatRoomService.getOrCreateDirectRoom(userId, peerId);
    }

    @GetMapping("/rooms/{roomId}/messages")
    public Page<ChatMessageResponse> messages(@AuthenticationPrincipal Long userId,
                                               @PathVariable Long roomId,
                                               @PageableDefault(size = 30) Pageable pageable) {
        chatRoomService.requireAccess(userId, roomId);
        return chatMessageRepository.findByRoomIdOrderBySentAtDesc(roomId, pageable)
                .map(m -> new ChatMessageResponse(m.getId(), m.getRoomId(), m.getSenderId(), m.getContent(), m.getSentAt()));
    }
}
