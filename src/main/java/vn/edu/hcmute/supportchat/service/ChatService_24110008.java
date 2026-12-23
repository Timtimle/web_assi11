package vn.edu.hcmute.supportchat.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.supportchat.dto.ConversationView_24110008;
import vn.edu.hcmute.supportchat.dto.MessageView_24110008;
import vn.edu.hcmute.supportchat.entity.ChatMessage_24110008;
import vn.edu.hcmute.supportchat.entity.Conversation_24110008;
import vn.edu.hcmute.supportchat.repository.ChatMessageRepository_24110008;
import vn.edu.hcmute.supportchat.repository.ConversationRepository_24110008;

@Service
public class ChatService_24110008 {
    private final ConversationRepository_24110008 conversations;
    private final ChatMessageRepository_24110008 messages;

    public ChatService_24110008(ConversationRepository_24110008 conversations,
                               ChatMessageRepository_24110008 messages) {
        this.conversations = conversations;
        this.messages = messages;
    }

    @Transactional
    public ConversationView_24110008 joinCustomer(String customerKey, String customerName) {
        if (customerKey == null || !customerKey.matches("[0-9a-fA-F-]{36}")) {
            throw new IllegalArgumentException("Mã khách hàng không hợp lệ.");
        }
        String name = customerName == null ? "" : customerName.trim();
        if (name.isEmpty() || name.length() > 60) {
            throw new IllegalArgumentException("Tên phải có từ 1 đến 60 ký tự.");
        }

        Conversation_24110008 conversation = conversations.findByCustomerKey(customerKey)
                .orElseGet(() -> new Conversation_24110008(UUID.randomUUID().toString(), customerKey, name));
        conversation.setCustomerName(name);
        return ConversationView_24110008.from(conversations.save(conversation));
    }

    @Transactional(readOnly = true)
    public List<ConversationView_24110008> listConversations() {
        return conversations.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(ConversationView_24110008::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageView_24110008> history(String conversationId) {
        getConversation(conversationId);
        List<ChatMessage_24110008> latest = new ArrayList<>(
                messages.findTop100ByConversationIdOrderByIdDesc(conversationId));
        Collections.reverse(latest);
        return latest.stream().map(MessageView_24110008::from).toList();
    }

    @Transactional
    public MessageView_24110008 addMessage(String conversationId, String sender, String text) {
        if (!"CUSTOMER".equals(sender) && !"AGENT".equals(sender)) {
            throw new IllegalArgumentException("Vai trò gửi tin không hợp lệ.");
        }
        String content = text == null ? "" : text.trim();
        if (content.isEmpty() || content.length() > 1000) {
            throw new IllegalArgumentException("Tin nhắn phải có từ 1 đến 1000 ký tự.");
        }
        Conversation_24110008 conversation = getConversation(conversationId);
        if (!"OPEN".equals(conversation.getStatus())) {
            throw new IllegalArgumentException("Cuộc trò chuyện đã đóng.");
        }
        String senderName = "AGENT".equals(sender) ? "Nhân viên hỗ trợ" : conversation.getCustomerName();
        ChatMessage_24110008 message = new ChatMessage_24110008(
                conversationId, sender, senderName, content);
        ChatMessage_24110008 saved = messages.save(message);
        conversation.setLastMessage(content.length() > 100 ? content.substring(0, 100) + "…" : content);
        conversation.setUpdatedAt(Instant.now());
        conversations.save(conversation);
        return MessageView_24110008.from(saved);
    }

    @Transactional
    public ConversationView_24110008 changeStatus(String conversationId, String status) {
        if (!"OPEN".equals(status) && !"CLOSED".equals(status)) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ.");
        }
        Conversation_24110008 conversation = getConversation(conversationId);
        conversation.setStatus(status);
        conversation.setUpdatedAt(Instant.now());
        return ConversationView_24110008.from(conversations.save(conversation));
    }

    @Transactional(readOnly = true)
    public ConversationView_24110008 getConversationView(String conversationId) {
        return ConversationView_24110008.from(getConversation(conversationId));
    }

    private Conversation_24110008 getConversation(String conversationId) {
        return conversations.findById(conversationId == null ? "" : conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cuộc trò chuyện."));
    }
}
