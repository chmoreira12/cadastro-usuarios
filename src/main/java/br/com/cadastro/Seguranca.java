package br.com.cadastro;

import java.util.Locale;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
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

    // As credenciais HTTP Basic são verificadas em cada requisição.
    @Bean
    SecurityFilterChain rotas(HttpSecurity http) throws Exception {
        // O Swagger lê o cookie e envia o token CSRF nas operações de escrita.
        var csrf = new CsrfTokenRequestAttributeHandler();
        csrf.setCsrfRequestAttributeName(null);

        return http
                .csrf(config -> config.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(csrf))
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> rotas
                        // A documentação é pública. Cada conta pode consultar a si mesma.
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // As sondas consultam apenas o estado, sem credenciais ou detalhes internos.
                        .requestMatchers("/actuator/health/liveness", "/actuator/health/readiness").permitAll()
                        .requestMatchers("/api/me").authenticated()
                        // A segunda verificação, sobre a conta alvo, ficará no serviço.
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasAnyRole("ADMIN", "GERENTE")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
