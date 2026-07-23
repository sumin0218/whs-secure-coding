package com.whs.securecoding.chat;

import com.whs.securecoding.chat.dto.ChatRoomResponse;
import com.whs.securecoding.user.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomParticipantRepository participantRepository;
    private final UserRepository userRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository,
                            ChatRoomParticipantRepository participantRepository,
                            UserRepository userRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.participantRepository = participantRepository;
        this.userRepository = userRepository;
    }

    public ChatRoom getGlobalRoom() {
        return chatRoomRepository.findByType(ChatRoomType.GLOBAL)
                .orElseThrow(() -> new IllegalStateException("전체 채팅방이 초기화되지 않았습니다"));
    }

    public List<ChatRoomResponse> listMyRooms(Long userId) {
        ChatRoom global = getGlobalRoom();
        List<ChatRoomParticipant> myParticipations = participantRepository.findByUserId(userId);

        List<ChatRoomResponse> result = new java.util.ArrayList<>();
        result.add(new ChatRoomResponse(global.getId(), global.getType(), null));

        for (ChatRoomParticipant participation : myParticipations) {
            Long roomId = participation.getRoomId();
            Long peerId = participantRepository.findByRoomId(roomId).stream()
                    .map(ChatRoomParticipant::getUserId)
                    .filter(id -> !id.equals(userId))
                    .findFirst()
                    .orElse(null);
            result.add(new ChatRoomResponse(roomId, ChatRoomType.DIRECT, peerId));
        }
        return result;
    }

    @Transactional
    public ChatRoomResponse getOrCreateDirectRoom(Long userId, Long peerId) {
        if (userId.equals(peerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "자기 자신과는 채팅할 수 없습니다");
        }
        if (!userRepository.existsById(peerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "상대방을 찾을 수 없습니다");
        }

        Long existingRoomId = participantRepository.findDirectRoomId(userId, peerId).orElse(null);
        if (existingRoomId != null) {
            return new ChatRoomResponse(existingRoomId, ChatRoomType.DIRECT, peerId);
        }

        ChatRoom room = chatRoomRepository.save(
                ChatRoom.builder().type(ChatRoomType.DIRECT).build());
        Instant now = Instant.now();
        participantRepository.save(new ChatRoomParticipant(null, room.getId(), userId, now));
        participantRepository.save(new ChatRoomParticipant(null, room.getId(), peerId, now));
        return new ChatRoomResponse(room.getId(), ChatRoomType.DIRECT, peerId);
    }

    public boolean canAccess(Long userId, Long roomId) {
        ChatRoom room = chatRoomRepository.findById(roomId).orElse(null);
        if (room == null) {
            return false;
        }
        if (room.getType() == ChatRoomType.GLOBAL) {
            return true;
        }
        return participantRepository.existsByRoomIdAndUserId(roomId, userId);
    }

    public ChatRoom requireAccess(Long userId, Long roomId) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (room.getType() != ChatRoomType.GLOBAL
                && !participantRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이 채팅방에 접근할 수 없습니다");
        }
        return room;
    }
}
