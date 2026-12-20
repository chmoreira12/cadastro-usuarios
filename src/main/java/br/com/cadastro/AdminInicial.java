package br.com.cadastro;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// O Spring executa o método run depois de preparar o banco.
@Component
public class AdminInicial implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final String senha;

    // O construtor recebe as dependências e a senha gerada pelo script.
    public AdminInicial(UsuarioRepository usuarios, PasswordEncoder codificador,
                        @Value("${ADMIN_PASSWORD}") String senha) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        // Um reinício mantém a conta e a senha existentes.
        if (usuarios.existsByPerfil(Perfil.ADMIN)) {
            return;
        }

        // Esta é a única rotina autorizada a criar o administrador.
        String hash = codificador.encode(senha);
        usuarios.save(new Usuario("Administrador", "admin@cadastro.local", hash, Perfil.ADMIN));
    }
}
