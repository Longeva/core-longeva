package com.example.projeto_longeva.WebAI.Controller;

import com.example.projeto_longeva.WebAI.Services.GoogleAiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/googleai")
public class GoogleAiController {

    @Autowired
    private GoogleAiServices googleAiServices;

    @PostMapping
    public String googleChat(@RequestBody String message) {
        return googleAiServices.chatGoogleGenai(message);
    }


}
