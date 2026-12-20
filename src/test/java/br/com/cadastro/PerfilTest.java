package br.com.cadastro;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

// Testes unitários usam somente Java, sem iniciar servidor ou banco.
class PerfilTest {
    @Test
    void adminGerenciaGerentesEUsuarios() {
        // A lista exata também prova que ADMIN não pode criar outro ADMIN.
        assertEquals(List.of(Perfil.GERENTE, Perfil.USUARIO), Perfil.ADMIN.gerenciaveis());
    }

    @Test
    void gerenteGerenciaSomenteUsuarios() {
        assertEquals(List.of(Perfil.USUARIO), Perfil.GERENTE.gerenciaveis());
    }

    @Test
    void usuarioNaoGerenciaContas() {
        assertTrue(Perfil.USUARIO.gerenciaveis().isEmpty());
    }
}
