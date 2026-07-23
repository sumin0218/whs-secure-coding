package com.whs.securecoding.chat;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatRoomParticipantRepository extends JpaRepository<ChatRoomParticipant, Long> {

    List<ChatRoomParticipant> findByUserId(Long userId);

    List<ChatRoomParticipant> findByRoomId(Long roomId);

    boolean existsByRoomIdAndUserId(Long roomId, Long userId);

    @Query("""
            select rp1.roomId from ChatRoomParticipant rp1
            join ChatRoomParticipant rp2 on rp1.roomId = rp2.roomId
            where rp1.userId = :userA and rp2.userId = :userB
            """)
    Optional<Long> findDirectRoomId(@Param("userA") Long userA, @Param("userB") Long userB);
}
