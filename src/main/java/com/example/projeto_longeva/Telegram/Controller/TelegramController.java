package com.example.projeto_longeva.Telegram.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.objects.Update;

import com.example.projeto_longeva.Messaging.IncomingMessage;
import com.example.projeto_longeva.Telegram.Services.TelegramServices;

@RestController
@RequestMapping("/api/v1/webhook/telegram")
public class TelegramController {

    private final TelegramServices telegramServices;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TelegramController(TelegramServices telegramServices) {
        this.telegramServices = telegramServices;
    }

    @PostMapping
    public ResponseEntity<Void> receiveUpdate(@RequestBody String rawUpdate) {
        Update update;
        try {
            update = objectMapper.readValue(rawUpdate, Update.class);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

        var message = update.getMessage();
        if (message == null || message.getText() == null) {
            return ResponseEntity.ok().build();
        }

        var incomingMessage = new IncomingMessage(
                message.getChatId().toString(),
                message.getFrom().getFirstName(),
                message.getText());
        telegramServices.handle(incomingMessage);
        return ResponseEntity.ok().build();
    }
}
