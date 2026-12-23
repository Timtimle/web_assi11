package vn.edu.hcmute.supportchat.dto;

import java.time.Instant;
import vn.edu.hcmute.supportchat.entity.Conversation_24110008;

public record ConversationView_24110008(
        String id,
        String customerName,
        String status,
        String lastMessage,
        Instant createdAt,
        Instant updatedAt) {
    public static ConversationView_24110008 from(Conversation_24110008 conversation) {
        return new ConversationView_24110008(
                conversation.getId(),
                conversation.getCustomerName(),
                conversation.getStatus(),
                conversation.getLastMessage(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}
