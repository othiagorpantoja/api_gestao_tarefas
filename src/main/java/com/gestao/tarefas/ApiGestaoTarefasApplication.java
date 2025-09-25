package com.gestao.tarefas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ApiGestaoTarefasApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGestaoTarefasApplication.class, args);
    }
}
