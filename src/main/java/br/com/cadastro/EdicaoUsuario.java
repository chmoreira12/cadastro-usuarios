package br.com.cadastro;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

// O PUT recebe apenas os dados editáveis. O perfil permanece o mesmo.
public record EdicaoUsuario(
        @NotBlank @Size(max = 100) @Schema(example = "Ana Lima") String nome,
        @NotBlank @Email @Size(max = 255) @Schema(example = "ana@example.com") String email) {
}
