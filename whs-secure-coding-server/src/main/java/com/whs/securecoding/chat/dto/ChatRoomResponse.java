package com.whs.securecoding.chat.dto;

import com.whs.securecoding.chat.ChatRoomType;

public record ChatRoomResponse(Long id, ChatRoomType type, Long peerId) {
}
