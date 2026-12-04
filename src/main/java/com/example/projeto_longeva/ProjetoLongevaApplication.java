package com.example.projeto_longeva;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ProjetoLongevaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjetoLongevaApplication.class, args);

    }

}

