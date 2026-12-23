package vn.edu.hcmute.supportchat.web;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.hcmute.supportchat.dto.ConversationView_24110008;
import vn.edu.hcmute.supportchat.dto.MessageView_24110008;
import vn.edu.hcmute.supportchat.service.ChatService_24110008;

@RestController
@RequestMapping("/api")
public class ChatApiController_24110008 {
    private final ChatService_24110008 chat;

    public ChatApiController_24110008(ChatService_24110008 chat) {
        this.chat = chat;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "transport", "WebSocket");
    }

    @GetMapping("/conversations")
    public List<ConversationView_24110008> conversations() {
        return chat.listConversations();
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageView_24110008> messages(@PathVariable String id) {
        return chat.history(id);
    }
}
