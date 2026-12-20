package br.com.cadastro;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

// Contrato de entrada do POST. O ID é atribuído pelo banco.
public record NovoUsuario(
        @NotBlank @Size(max = 100) @Schema(example = "Ana Lima") String nome,
        @NotBlank @Email @Size(max = 255) @Schema(example = "ana@example.com") String email,
        // O serviço também verifica o limite do BCrypt em bytes.
        @NotBlank @Size(min = 8, max = 72) @Schema(example = "Exemplo123") String senha,
        @NotNull @Schema(example = "USUARIO", allowableValues = {"USUARIO", "GERENTE"}) Perfil perfil) {
}
