package org.nabil.chat_bot.agents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.time.Duration;

@Service
public class AiAgent {
    private static final Logger logger = LoggerFactory.getLogger(AiAgent.class);
    private final WebClient mcpWebClient;

    public AiAgent(WebClient mcpWebClient) {
        this.mcpWebClient = mcpWebClient;
        logger.info("AiAgent initialized with WebClient");
    }

    public String askAgent(String question) {
        logger.info("Sending question to MCP server: {}", question);
        try {
            return mcpWebClient.post()
                    .uri("/v1/chat/completions")  // Updated endpoint
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of(
                            "messages", List.of(Map.of(
                                    "role", "user",
                                    "content", question
                            )),
                            "model", "gpt-4"
                    ))
                    .retrieve()
                    .onStatus(
                            status -> status.isError(),
                            response -> response.bodyToMono(String.class)
                                    .defaultIfEmpty("No error details")
                                    .flatMap(error -> {
                                        logger.error("MCP server error: Status={}, Response={}",
                                                response.statusCode(), error);
                                        return Mono.error(new RuntimeException("Error from MCP server: " + response.statusCode()));
                                    })
                    )
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .doOnSuccess(response -> logger.info("Successfully received response from MCP"))
                    .onErrorResume(WebClientResponseException.class, e -> {
                        logger.error("WebClientResponseException: Status={}, Response={}",
                                e.getStatusCode(), e.getResponseBodyAsString(), e);
                        return Mono.just("I'm sorry, the MCP server returned an error: " +
                                e.getStatusCode() + " - " + e.getStatusText());
                    })
                    .onErrorResume(e -> {
                        logger.error("Unexpected error in askAgent", e);
                        return Mono.just("I'm sorry, I encountered an unexpected error: " + e.getMessage());
                    })
                    .block();
        } catch (Exception e) {
            logger.error("Exception in askAgent", e);
            return "I'm sorry, I encountered an error: " + e.getMessage();
        }
    }
}
