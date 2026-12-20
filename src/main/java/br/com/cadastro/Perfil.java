package br.com.cadastro;

// O enum limita os valores aceitos na aplicação.
public enum Perfil {
    ADMIN, GERENTE, USUARIO;

    // A mesma lista controla quais contas podem ser vistas e modificadas.
    public java.util.List<Perfil> gerenciaveis() {
        return switch (this) {
            case ADMIN -> java.util.List.of(GERENTE, USUARIO);
            case GERENTE -> java.util.List.of(USUARIO);
            case USUARIO -> java.util.List.of();
        };
    }
}
