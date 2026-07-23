package com.whs.securecoding.chat;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ChatDataInitializer implements ApplicationRunner {

    private final ChatRoomRepository chatRoomRepository;

    public ChatDataInitializer(ChatRoomRepository chatRoomRepository) {
        this.chatRoomRepository = chatRoomRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (chatRoomRepository.findByType(ChatRoomType.GLOBAL).isEmpty()) {
            chatRoomRepository.save(ChatRoom.builder().type(ChatRoomType.GLOBAL).build());
        }
    }
}
