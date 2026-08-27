package com.example.projeto_longeva.LocalAI.Controller;

import com.example.projeto_longeva.LocalAI.Services.LocalAIServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rag")
public class LocalAIController {

    @Autowired
    private LocalAIServices localAIServices;

    @PostMapping
    public String chat(@RequestBody String message) {
        return localAIServices.chatOllama(message);
    }
}
