package br.com.cadastro;


import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;
import static org.mockito.Mockito.*;

// PostgreSQL real, cache em memória e produtor simulado para rodar sem Redis e Kafka.
@SpringBootTest(properties = "spring.cache.type=simple")
@ActiveProfiles({"integracoes", "test"})
class IntegracoesIT {
    @Autowired UsuarioService servico;
    @Autowired TransactionTemplate transacao;
    @MockitoBean KafkaTemplate<String, String> kafka;

    // Um endereço único impede interferência entre execuções no banco de teste.
    private NovoUsuario dados() {
        return new NovoUsuario("Ana", UUID.randomUUID() + "@example.com", "senha-teste", Perfil.GERENTE);
    }

    @Test
    void publicaSomenteOIdAposConfirmacao() {
        // O envio assíncrono simulado termina com sucesso.
        when(kafka.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));
        String id = servico.criar(Perfil.ADMIN, dados()).id().toString();
        verify(kafka).send("conta-criada", id, id);
    }

    @Test
    void rollbackNaoPublica() {
        // Simulamos um erro posterior ao cadastro dentro da mesma transação.
        transacao.executeWithoutResult(status -> {
            servico.criar(Perfil.ADMIN, dados());
            status.setRollbackOnly();
        });
        verifyNoInteractions(kafka);
    }
}
