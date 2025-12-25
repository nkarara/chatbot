package org.nabil.chat_bot.controller;

import org.nabil.chat_bot.agents.AiAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    private final AiAgent aiAgent;

    public TestController(AiAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @GetMapping("/test")
    public String test(@RequestParam(required = false, defaultValue = "Hello") String message) {
        return """
            <h1>Chat Bot Test</h1>
            <p>Send a message to the bot: <a href="/test?message=Hello">Test with "Hello"</a></p>
            <p>Response: %s</p>
            """.formatted(aiAgent.askAgent(message));
    }
}
