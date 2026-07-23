package com.whs.securecoding.chat.dto;

import java.time.Instant;

public record ChatMessageResponse(Long id, Long roomId, Long senderId, String content, Instant sentAt) {
}
