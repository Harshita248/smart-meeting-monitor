package com.smartmeeting.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${app.websocket.endpoint:/ws}")
    private String wsEndpoint;

    @Value("${app.websocket.topic-prefix:/topic}")
    private String topicPrefix;

    @Value("${app.websocket.app-destination-prefix:/app}")
    private String appPrefix;

    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private String allowedOrigins;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // In-memory broker for Phase 1; swap for RabbitMQ/Kafka relay in production
        registry.enableSimpleBroker(topicPrefix, "/queue");
        registry.setApplicationDestinationPrefixes(appPrefix);
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(wsEndpoint)
                // Allow comma-separated origins from config
                .setAllowedOriginPatterns(allowedOrigins.split(","))
                .withSockJS();
    }
}
