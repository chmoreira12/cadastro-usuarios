package br.com.cadastro;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// A suíte atravessa filtros, controller, serviço, JPA e PostgreSQL.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsuarioIT {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    // Credenciais fictícias do banco descartável.
    private static final String ADMIN = "admin@cadastro.local";
    private static final String SENHA = "teste-usuario-123";
    private static final String ROTA = "/api/usuarios";

    // HTTP Basic codifica o par e-mail e senha para o cabeçalho HTTP.
    private String login(String email) {
        String senha = email.equals(ADMIN) ? "teste-admin-123" : SENHA;
        byte[] par = (email + ":" + senha).getBytes(StandardCharsets.UTF_8);
        return "Basic " + Base64.getEncoder().encodeToString(par);
    }

    @Test
    void exigeLogin() throws Exception {
        api.perform(get(ROTA)).andExpect(status().isUnauthorized());
    }

    @Test
    void administradorInicialConsegueEntrar() throws Exception {
        // O contrato de saída também precisa proteger os dados sensíveis.
        api.perform(get("/api/me").header("Authorization", login(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("ADMIN"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    // Cada cenário usa e-mails únicos para funcionar em qualquer ordem.
    private String emailNovo() {
        return UUID.randomUUID() + "@example.com";
    }

    // Reproduz a leitura do cookie e o envio do cabeçalho feitos pelo Swagger.
    private ResultActions enviar(MockHttpServletRequestBuilder pedido, String email) throws Exception {
        var cookie = api.perform(get("/api/me").header("Authorization", login(email)))
                .andExpect(status().isOk()).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return api.perform(pedido.header("Authorization", login(email))
                .cookie(cookie).header("X-XSRF-TOKEN", cookie.getValue()));
    }

    // Monta o mesmo JSON do formulário de criação.
    private ResultActions cadastrar(String autor, String email, String perfil) throws Exception {
        String corpo = json.writeValueAsString(Map.of("nome", "Ana", "email", email,
                "senha", SENHA, "perfil", perfil));
        return enviar(post(ROTA).contentType("application/json").content(corpo), autor);
    }

    // Extrai o ID que o banco realmente gerou.
    private long id(ResultActions resposta) throws Exception {
        String corpo = resposta.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get("id").asLong();
    }

    @Test
    void gerenteRealizaCrudDeUsuario() throws Exception {
        String gerente = emailNovo();
        cadastrar(ADMIN, gerente, "GERENTE").andExpect(status().isCreated());
        String email = emailNovo();
        long codigo = id(cadastrar(gerente, email, "USUARIO"));
        String caminho = ROTA + "/" + codigo;

        // A listagem do gerente não deve incluir outros gerentes.
        enviar(get(ROTA), gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email").value(org.hamcrest.Matchers.hasItem(email)))
                .andExpect(jsonPath("$[?(@.perfil != 'USUARIO')]").isEmpty());

        String dados = json.writeValueAsString(Map.of("nome", "Lia", "email", emailNovo()));
        enviar(put(caminho).contentType("application/json").content(dados), gerente)
                .andExpect(status().isOk());
        enviar(get(caminho), gerente).andExpect(jsonPath("$.nome").value("Lia"));
        enviar(delete(caminho), gerente).andExpect(status().isNoContent());
        enviar(get(caminho), gerente).andExpect(status().isNotFound());
    }

    @Test
    void bloqueiaAcessoEntreGerentes() throws Exception {
        String gerente = emailNovo();
        cadastrar(ADMIN, gerente, "GERENTE").andExpect(status().isCreated());
        String caminho = ROTA + "/" + id(cadastrar(ADMIN, emailNovo(), "GERENTE"));

        // Conhecer o ID de outra gerente não concede acesso a ela.
        cadastrar(gerente, emailNovo(), "GERENTE").andExpect(status().isForbidden());
        enviar(get(caminho), gerente).andExpect(status().isForbidden());
        enviar(delete(caminho), gerente).andExpect(status().isForbidden());
        enviar(delete(caminho), ADMIN).andExpect(status().isNoContent());
    }

    @Test
    void protegeAdministrador() throws Exception {
        cadastrar(ADMIN, emailNovo(), "ADMIN").andExpect(status().isForbidden());
        // Obtém o ID da conta inicial sem pressupor que vale 1.
        String corpo = enviar(get("/api/me"), ADMIN).andReturn().getResponse().getContentAsString();
        long codigo = json.readTree(corpo).get("id").asLong();
        enviar(delete(ROTA + "/" + codigo), ADMIN).andExpect(status().isForbidden());
    }

    @Test
    void usuarioComumSoConsultaSeuPerfil() throws Exception {
        String email = emailNovo();
        cadastrar(ADMIN, email, "USUARIO").andExpect(status().isCreated());
        enviar(get("/api/me"), email).andExpect(jsonPath("$.email").value(email));
        enviar(get(ROTA), email).andExpect(status().isForbidden());
        cadastrar(email, emailNovo(), "USUARIO").andExpect(status().isForbidden());
    }

    @Test
    void rejeitaEmailInvalidoOuRepetido() throws Exception {
        // A validação e a restrição de unicidade respondem com códigos diferentes.
        cadastrar(ADMIN, "invalido", "USUARIO").andExpect(status().isBadRequest());
        String email = emailNovo();
        cadastrar(ADMIN, email, "USUARIO").andExpect(status().isCreated());
        cadastrar(ADMIN, email, "USUARIO").andExpect(status().isConflict());
    }

    @Test
    void adminPodeEditarGerenteMasGerenteNaoPodeEditarOutro() throws Exception {
        String gerente = emailNovo();
        cadastrar(ADMIN, gerente, "GERENTE").andExpect(status().isCreated());
        String caminho = ROTA + "/" + id(cadastrar(ADMIN, emailNovo(), "GERENTE"));
        String corpo = json.writeValueAsString(Map.of("nome", "Bia", "email", emailNovo()));

        // O alvo e o JSON são os mesmos. Só as credenciais mudam.
        enviar(put(caminho).contentType("application/json").content(corpo), gerente)
                .andExpect(status().isForbidden());
        enviar(put(caminho).contentType("application/json").content(corpo), ADMIN)
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Bia"))
                .andExpect(jsonPath("$.perfil").value("GERENTE"));
    }

    @Test
    void rejeitaTentativaDePromocaoNoPut() throws Exception {
        String gerente = emailNovo();
        cadastrar(ADMIN, gerente, "GERENTE").andExpect(status().isCreated());
        String caminho = ROTA + "/" + id(cadastrar(gerente, emailNovo(), "USUARIO"));

        // O contrato de edição não permite incluir o campo perfil.
        String corpo = json.writeValueAsString(Map.of("nome", "Bia", "email", emailNovo(), "perfil", "ADMIN"));
        enviar(put(caminho).contentType("application/json").content(corpo), gerente)
                .andExpect(status().isBadRequest());
        enviar(get(caminho), ADMIN).andExpect(jsonPath("$.perfil").value("USUARIO"));
    }


    @Test
    void sondasPublicasNaoExigemLogin() throws Exception {
        // As duas URLs precisam funcionar antes de qualquer login.
        for (String sonda : java.util.List.of("liveness", "readiness")) {
            api.perform(get("/actuator/health/" + sonda))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"))
                    .andExpect(jsonPath("$.components").doesNotExist());
        }
    }

}
