package vn.edu.hcmute.supportchat.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hcmute.supportchat.entity.Conversation_24110008;

public interface ConversationRepository_24110008 extends JpaRepository<Conversation_24110008, String> {
    Optional<Conversation_24110008> findByCustomerKey(String customerKey);
    List<Conversation_24110008> findAllByOrderByUpdatedAtDesc();
}
