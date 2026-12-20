package br.com.cadastro;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Centraliza as respostas de erro dos controllers e evita devolver senhas ou SQL.
@RestControllerAdvice
public class ErrosApi {
    // JSON inválido ou campos que não passam pela validação.
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ProblemDetail entradaInvalida() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Confira os campos enviados.");
    }

    // A restrição UNIQUE do banco também protege contra cadastros simultâneos.
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflito() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Conflito nos dados. Confira o e-mail.");
    }

    // Mantém o código escolhido pelas regras do serviço.
    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail regra(ResponseStatusException erro) {
        String mensagem = switch (erro.getStatusCode().value()) {
            case 403 -> "Seu perfil não pode gerenciar esta conta.";
            case 404 -> "Conta não encontrada.";
            case 400 -> "A senha deve ter no máximo 72 bytes.";
            default -> "Confira as credenciais.";
        };
        return ProblemDetail.forStatusAndDetail(erro.getStatusCode(), mensagem);
    }
}
