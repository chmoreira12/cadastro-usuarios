package br.com.cadastro;

// A API devolve somente dados de identificação, sem senha ou hash.
public record UsuarioResposta(Long id, String nome, String email, Perfil perfil) {
    // Converte a entidade para o JSON de saída.
    public static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome(),
                usuario.getEmail(), usuario.getPerfil());
    }
}
