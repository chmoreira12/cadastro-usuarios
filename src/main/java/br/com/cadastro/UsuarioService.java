package br.com.cadastro;

import java.util.List;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// As regras de negócio ficam no serviço para serem reutilizadas pelos endpoints.
@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;

    // O Spring injeta os dois objetos necessários pelo construtor.
    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    // O login autenticado identifica o solicitante. O cliente não escolhe seu próprio papel.
    public Usuario atual(String email) {
        return usuarios.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    // Verifica tanto o perfil solicitado no POST quanto o perfil real de uma conta existente.
    private void autorizar(Perfil solicitante, Perfil alvo) {
        if (!solicitante.gerenciaveis().contains(alvo)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    // A transação confirma a criação ou desfaz a operação se houver erro.
    @Transactional
    public UsuarioResposta criar(Perfil solicitante, NovoUsuario dados) {
        autorizar(solicitante, dados.perfil());
        // Caracteres acentuados podem ocupar mais de um byte em UTF-8.
        if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String hash = codificador.encode(dados.senha());
        Usuario novo = new Usuario(dados.nome(), dados.email(), hash, dados.perfil());
        return UsuarioResposta.de(usuarios.save(novo));
    }
}
