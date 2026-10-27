package com.example.projeto_longeva.channel.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import com.example.projeto_longeva.channel.MessagingChannel;

@Component
public class TelegramAdapter implements MessagingChannel {

    private final TelegramClient telegramClient;

    public TelegramAdapter(@Value("${TELEGRAM_KEY}") String botToken) {
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    @Override
    public void sendText(String chatId, String text) {
        try {
            telegramClient.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .build());
        } catch (TelegramApiException e) {
            System.err.println("Erro ao enviar mensagem no Telegram: " + e.getMessage());
            e.printStackTrace();
        }
    }
}