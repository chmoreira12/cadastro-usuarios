package br.com.notificacoes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Este processo independente conhece apenas o Kafka.
@SpringBootApplication
public class NotificacoesApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificacoesApplication.class, args);
    }
}
