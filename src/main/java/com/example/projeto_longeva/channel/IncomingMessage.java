package com.example.projeto_longeva.channel;

public record IncomingMessage(String chatId, String senderName, String text) {
}
