package br.com.cadastro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository fornece save, findById e delete. Long é o tipo da chave.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // O Spring monta a consulta pelo nome do método. Optional permite ausência.
    Optional<Usuario> findByEmail(String email);

    // Evita recriar a conta inicial quando a aplicação reinicia.
    boolean existsByPerfil(Perfil perfil);

    // A lista já sai do banco filtrada e em ordem de cadastro.
    List<Usuario> findByPerfilInOrderById(List<Perfil> perfis);
}
