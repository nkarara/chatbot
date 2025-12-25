package org.nabil.chat_bot.telegram;

import jakarta.annotation.PostConstruct;
import org.nabil.chat_bot.agents.AiAgent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    private final AiAgent aiAgent;
    private final String botToken;
    private final String botUsername;

    @Autowired
    public TelegramBot(AiAgent aiAgent,
                       @Value("${telegram.api.key}") String botToken,
                       @Value("${telegram.bot.username}") String botUsername) throws TelegramApiException {
        super(botToken);
        this.aiAgent = aiAgent;
        this.botToken = botToken;
        this.botUsername = botUsername;

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        try {
            botsApi.registerBot(this);
            System.out.println("Telegram bot started successfully!");
        } catch (TelegramApiException e) {
            System.err.println("Error registering bot: " + e.getMessage());
            throw e;
        }
    }

    @PostConstruct
    public void init() {
        System.out.println("Telegram bot initialized with username: " + botUsername);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        String messageText = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();

        try {
            sendTypingAction(chatId);
            String response = aiAgent.askAgent(messageText);
            sendTextMessage(chatId, response);
        } catch (Exception e) {
            sendTextMessage(chatId, "Sorry, I encountered an error: " + e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    private void sendTextMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send message: " + e.getMessage());
        }
    }

    private void sendTypingAction(Long chatId) {
        SendChatAction action = new SendChatAction();
        action.setChatId(chatId.toString());
        action.setAction(ActionType.TYPING);
        try {
            execute(action);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send typing action: " + e.getMessage());
        }
    }
}