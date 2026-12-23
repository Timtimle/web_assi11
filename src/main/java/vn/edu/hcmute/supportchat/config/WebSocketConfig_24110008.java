package vn.edu.hcmute.supportchat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import vn.edu.hcmute.supportchat.websocket.ChatSocketHandler_24110008;

@Configuration
@EnableWebSocket
public class WebSocketConfig_24110008 implements WebSocketConfigurer {
    private final ChatSocketHandler_24110008 handler;

    public WebSocketConfig_24110008(ChatSocketHandler_24110008 handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/chat");
    }
}
