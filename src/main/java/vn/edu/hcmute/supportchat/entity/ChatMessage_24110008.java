package vn.edu.hcmute.supportchat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "chat_messages")
public class ChatMessage_24110008 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 36)
    private String conversationId;

    @Column(nullable = false, length = 12)
    private String sender;

    @Column(nullable = false, length = 60)
    private String senderName;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(nullable = false)
    private Instant createdAt;

    protected ChatMessage_24110008() {}

    public ChatMessage_24110008(String conversationId, String sender, String senderName, String text) {
        this.conversationId = conversationId;
        this.sender = sender;
        this.senderName = senderName;
        this.text = text;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getConversationId() { return conversationId; }
    public String getSender() { return sender; }
    public String getSenderName() { return senderName; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
}
