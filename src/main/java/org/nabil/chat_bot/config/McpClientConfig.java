package org.nabil.chat_bot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class McpClientConfig {
    
    @Bean
    public WebClient mcpWebClient() {
        return WebClient.builder()
            .baseUrl("http://localhost:8989")  // Changed from http://localhost:8989/mcp
            .defaultHeader(HttpHeaders.ACCEPT, "text/event-stream")
            .build();
    }
}
