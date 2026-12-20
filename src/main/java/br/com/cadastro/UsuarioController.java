package br.com.cadastro;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// O controller traduz requisições HTTP em chamadas ao serviço.
@RestController
@RequestMapping("/api")
public class UsuarioController {
    private final UsuarioService servico;

    // O Spring entrega uma instância pronta do serviço.
    public UsuarioController(UsuarioService servico) {
        this.servico = servico;
    }

    // Principal contém a identidade validada pelo Spring Security.
    private Perfil perfil(Principal login) {
        return servico.atual(login.getName()).getPerfil();
    }

    // Qualquer pessoa autenticada pode conferir sua própria conta.
    @GetMapping("/me")
    public UsuarioResposta meuPerfil(Principal login) {
        return UsuarioResposta.de(servico.atual(login.getName()));
    }

    // @RequestBody lê o JSON e @Valid aplica as regras do record.
    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResposta criar(Principal login, @Valid @RequestBody NovoUsuario dados) {
        return servico.criar(perfil(login), dados);
    }

    // GET sem ID retorna a lista permitida, inclusive uma lista vazia.
    @GetMapping("/usuarios")
    public List<UsuarioResposta> listar(Principal login) {
        return servico.listar(perfil(login));
    }

    // @PathVariable converte o trecho da URL em Long.
    @GetMapping("/usuarios/{id}")
    public UsuarioResposta consultar(Principal login, @PathVariable Long id) {
        return servico.consultar(perfil(login), id);
    }

    // PUT substitui os dois campos editáveis da conta indicada.
    @PutMapping("/usuarios/{id}")
    public UsuarioResposta editar(Principal login, @PathVariable Long id,
                                  @Valid @RequestBody EdicaoUsuario dados) {
        return servico.editar(perfil(login), id, dados);
    }

    // Uma exclusão bem-sucedida retorna 204, sem corpo na resposta.
    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Principal login, @PathVariable Long id) {
        servico.excluir(perfil(login), id);
    }
}
