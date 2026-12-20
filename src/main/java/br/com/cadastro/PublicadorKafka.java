package br.com.cadastro;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// A API básica continua funcionando sem um broker.
@Component
@Profile("integracoes")
public class PublicadorKafka {
    private static final Logger log = LoggerFactory.getLogger(PublicadorKafka.class);
    private final KafkaTemplate<String, String> kafka;

    public PublicadorKafka(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    // Por padrão o listener só roda após o commit. Um rollback não gera boas-vindas.
    @TransactionalEventListener
    public void publicar(ContaCriada evento) {
        String id = evento.id().toString();
        try {
            // A mesma conta usa a mesma chave. O corpo contém somente o ID.
            kafka.send("conta-criada", id, id).whenComplete((resultado, erro) -> {
                if (erro != null) log.warn("Falha na entrega da conta {}", id, erro);
            });
        } catch (RuntimeException erro) {
            // Se o broker estiver inacessível, o cadastro já confirmado continua válido.
            log.warn("Falha ao publicar a conta {}", id, erro);
        }
    }
}
