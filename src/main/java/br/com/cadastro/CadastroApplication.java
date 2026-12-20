package br.com.cadastro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// O Spring procura componentes neste pacote e nos subpacotes.
@SpringBootApplication
public class CadastroApplication {
    public static void main(String[] args) {
        // Inicia a aplicação e o servidor HTTP.
        SpringApplication.run(CadastroApplication.class, args);
    }
}
