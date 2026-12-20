package br.com.cadastro;

import jakarta.validation.constraints.*;

// O PUT recebe apenas os dados editáveis. O perfil permanece o mesmo.
public record EdicaoUsuario(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 255) String email) {
}
