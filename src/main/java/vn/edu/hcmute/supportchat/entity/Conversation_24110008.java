package vn.edu.hcmute.supportchat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "conversations")
public class Conversation_24110008 {
    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, unique = true, length = 80)
    private String customerKey;

    @Column(nullable = false, length = 60)
    private String customerName;

    @Column(nullable = false, length = 12)
    private String status;

    @Column(length = 250)
    private String lastMessage;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Conversation_24110008() {}

    public Conversation_24110008(String id, String customerKey, String customerName) {
        this.id = id;
        this.customerKey = customerKey;
        this.customerName = customerName;
        this.status = "OPEN";
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.lastMessage = "";
    }

    public String getId() { return id; }
    public String getCustomerKey() { return customerKey; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public String getLastMessage() { return lastMessage; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setStatus(String status) { this.status = status; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
