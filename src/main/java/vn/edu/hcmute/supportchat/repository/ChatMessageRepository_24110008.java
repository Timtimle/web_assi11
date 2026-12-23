package vn.edu.hcmute.supportchat.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.supportchat.entity.ChatMessage_24110008;

public interface ChatMessageRepository_24110008 extends JpaRepository<ChatMessage_24110008, Long> {
    List<ChatMessage_24110008> findTop100ByConversationIdOrderByIdDesc(String conversationId);
}
