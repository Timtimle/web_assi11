package vn.edu.hcmute.supportchat.dto;

import java.time.Instant;
import vn.edu.hcmute.supportchat.entity.ChatMessage_24110008;

public record MessageView_24110008(
        Long id,
        String conversationId,
        String sender,
        String senderName,
        String text,
        Instant createdAt) {
    public static MessageView_24110008 from(ChatMessage_24110008 message) {
        return new MessageView_24110008(
                message.getId(),
                message.getConversationId(),
                message.getSender(),
                message.getSenderName(),
                message.getText(),
                message.getCreatedAt()
        );
    }
}
