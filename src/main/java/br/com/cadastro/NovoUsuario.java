package br.com.cadastro;

import jakarta.validation.constraints.*;

// Contrato de entrada do POST. O ID é atribuído pelo banco.
public record NovoUsuario(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 255) String email,
        // O serviço também verifica o limite do BCrypt em bytes.
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotNull Perfil perfil) {
}
