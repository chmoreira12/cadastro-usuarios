package br.com.cadastro;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// O botão Authorize permite testar a API com o e-mail e a senha da conta.
@Configuration
@SecurityScheme(name = "login", type = SecuritySchemeType.HTTP, scheme = "basic")
@OpenAPIDefinition(
        info = @Info(title = "Cadastro de usuários", version = "1.0",
                description = "Entre em Authorize. Use ADMIN ou GERENTE para administrar contas."),
        security = @SecurityRequirement(name = "login"))
public class Documentacao {
}
