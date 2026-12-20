package br.com.cadastro;

import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class Seguranca {
    // A criação e o login compartilham o mesmo algoritmo de senha.
    @Bean
    PasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    // O Spring Security chama esta função para localizar a conta pelo e-mail.
    @Bean
    UserDetailsService contas(UsuarioRepository usuarios) {
        return email -> {
            Usuario conta = usuarios.findByEmail(email.strip().toLowerCase(Locale.ROOT))
                    .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));

            // O Spring confere a senha com BCrypt e acrescenta ROLE_ ao perfil.
            return User.withUsername(conta.getEmail())
                    .password(conta.getSenhaHash())
                    .roles(conta.getPerfil().name())
                    .build();
        };
    }
}
