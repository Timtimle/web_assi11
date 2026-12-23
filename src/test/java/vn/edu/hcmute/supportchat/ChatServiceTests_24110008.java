package vn.edu.hcmute.supportchat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vn.edu.hcmute.supportchat.dto.ConversationView_24110008;
import vn.edu.hcmute.supportchat.service.ChatService_24110008;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:websocket_tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.port=0"
})
class ChatServiceTests_24110008 {
    @Autowired
    private ChatService_24110008 chat;

    @Test
    void customerAndAgentCanChatAndCloseConversation() {
        ConversationView_24110008 conversation = chat.joinCustomer(
                UUID.randomUUID().toString(), "Khách thử nghiệm");
        assertThat(chat.listConversations()).extracting(ConversationView_24110008::id)
                .contains(conversation.id());

        chat.addMessage(conversation.id(), "CUSTOMER", "Xin chào!");
        chat.addMessage(conversation.id(), "AGENT", "Mình có thể hỗ trợ gì?");
        assertThat(chat.history(conversation.id())).hasSize(2);
        assertThat(chat.history(conversation.id()).get(1).sender()).isEqualTo("AGENT");

        chat.changeStatus(conversation.id(), "CLOSED");
        assertThatThrownBy(() -> chat.addMessage(conversation.id(), "CUSTOMER", "Tin mới"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
