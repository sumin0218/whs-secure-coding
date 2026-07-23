package com.whs.securecoding.chat;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByType(ChatRoomType type);

    List<ChatRoom> findByIdIn(List<Long> ids);
}
