package br.com.notificacoes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BoasVindas {
    private static final Logger log = LoggerFactory.getLogger(BoasVindas.class);

    // O Spring chama este método quando o grupo recebe um ID pelo tópico.
    @KafkaListener(topics = "conta-criada")
    public void receber(String id) {
        // Simulamos a notificação no terminal para dispensar um provedor de e-mail.
        log.info("Boas-vindas à conta {}", id);
    }
}
