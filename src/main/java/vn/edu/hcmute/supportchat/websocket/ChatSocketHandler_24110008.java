package vn.edu.hcmute.supportchat.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import vn.edu.hcmute.supportchat.dto.ConversationView_24110008;
import vn.edu.hcmute.supportchat.dto.MessageView_24110008;
import vn.edu.hcmute.supportchat.service.ChatService_24110008;

@Component
public class ChatSocketHandler_24110008 extends TextWebSocketHandler {
    private final ChatService_24110008 chat;
    private final ObjectMapper mapper;
    private final Map<String, Client> clients = new ConcurrentHashMap<>();

    public ChatSocketHandler_24110008(ChatService_24110008 chat, ObjectMapper mapper) {
        this.chat = chat;
        this.mapper = mapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        clients.put(session.getId(), new Client(session, "GUEST", null));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
        Client client = clients.get(session.getId());
        if (client == null) {
            return;
        }
        try {
            JsonNode body = mapper.readTree(textMessage.getPayload());
            String type = body.path("type").asText("");
            switch (type) {
                case "hello" -> hello(client, body);
                case "open" -> open(client, body);
                case "send" -> sendMessage(client, body);
                case "set-status" -> setStatus(client, body);
                default -> send(client, Map.of("type", "error", "message", "Yêu cầu không hợp lệ."));
            }
        } catch (IllegalArgumentException exception) {
            send(client, Map.of("type", "error", "message", exception.getMessage()));
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            send(client, Map.of("type", "error", "message", "Dữ liệu JSON không hợp lệ."));
        }
    }

    private void hello(Client client, JsonNode body) throws IOException {
        String role = body.path("role").asText("");
        if ("CUSTOMER".equals(role)) {
            ConversationView_24110008 conversation = chat.joinCustomer(
                    body.path("customerKey").asText(""),
                    body.path("name").asText(""));
            clients.put(client.session().getId(), new Client(client.session(), role, conversation.id()));
            send(client, Map.of("type", "ready", "conversation", conversation));
            send(client, Map.of("type", "history", "conversationId", conversation.id(),
                    "messages", chat.history(conversation.id())));
            broadcastConversationList();
        } else if ("AGENT".equals(role)) {
            clients.put(client.session().getId(), new Client(client.session(), role, null));
            send(client, Map.of("type", "conversation-list", "conversations", chat.listConversations()));
        } else {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
    }

    private void open(Client client, JsonNode body) throws IOException {
        requireAgent(client);
        String id = body.path("conversationId").asText("");
        ConversationView_24110008 conversation = chat.getConversationView(id);
        send(client, Map.of("type", "history", "conversationId", id,
                "messages", chat.history(id), "conversation", conversation));
    }

    private void sendMessage(Client client, JsonNode body) throws IOException {
        if (!"CUSTOMER".equals(client.role()) && !"AGENT".equals(client.role())) {
            throw new IllegalArgumentException("Bạn chưa mở phiên trò chuyện.");
        }
        String id = "CUSTOMER".equals(client.role())
                ? client.conversationId()
                : body.path("conversationId").asText("");
        MessageView_24110008 message = chat.addMessage(id, client.role(), body.path("text").asText(""));
        Map<String, Object> event = Map.of("type", "message", "message", message);
        for (Client destination : clients.values()) {
            if ("AGENT".equals(destination.role())
                    || ("CUSTOMER".equals(destination.role()) && id.equals(destination.conversationId()))) {
                send(destination, event);
            }
        }
        broadcastConversationList();
    }

    private void setStatus(Client client, JsonNode body) throws IOException {
        requireAgent(client);
        ConversationView_24110008 conversation = chat.changeStatus(
                body.path("conversationId").asText(""), body.path("status").asText(""));
        for (Client destination : clients.values()) {
            if ("AGENT".equals(destination.role())
                    || ("CUSTOMER".equals(destination.role())
                        && conversation.id().equals(destination.conversationId()))) {
                send(destination, Map.of("type", "conversation-updated", "conversation", conversation));
            }
        }
        broadcastConversationList();
    }

    private void requireAgent(Client client) {
        if (!"AGENT".equals(client.role())) {
            throw new IllegalArgumentException("Chỉ dành cho nhân viên hỗ trợ.");
        }
    }

    private void broadcastConversationList() throws IOException {
        Map<String, Object> event = Map.of("type", "conversation-list",
                "conversations", chat.listConversations());
        for (Client client : clients.values()) {
            if ("AGENT".equals(client.role())) {
                send(client, event);
            }
        }
    }

    private void send(Client client, Object data) throws IOException {
        WebSocketSession session = client.session();
        if (session.isOpen()) {
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(mapper.writeValueAsString(data)));
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        clients.remove(session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        clients.remove(session.getId());
        try {
            if (session.isOpen()) {
                session.close(CloseStatus.SERVER_ERROR);
            }
        } catch (IOException ignored) {
            // Session is already unavailable.
        }
    }

    private record Client(WebSocketSession session, String role, String conversationId) {}
}
