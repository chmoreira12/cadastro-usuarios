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
}
