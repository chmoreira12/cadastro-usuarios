package br.com.cadastro;

import jakarta.persistence.*;

// Uma instância desta classe representa uma linha na tabela usuarios.
@Entity
@Table(name = "usuarios")
public class Usuario {
    // O PostgreSQL gera o identificador na inserção.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;

    // O hash é usado apenas para verificar o login.
    @Column(name = "senha_hash")
    private String senhaHash;

    // Salva o texto GERENTE, por exemplo, em vez de sua posição no enum.
    @Enumerated(EnumType.STRING)
    private Perfil perfil;

    // O Hibernate usa este construtor para carregar registros do banco.
    protected Usuario() {}

    public Usuario(String nome, String email, String senhaHash, Perfil perfil) {
        editar(nome, email);
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    // A edição só pode mudar estes dois campos.
    public void editar(String nome, String email) {
        this.nome = nome.strip();
        this.email = email.strip().toLowerCase(java.util.Locale.ROOT);
    }

    // Os getters permitem a leitura dos campos pelas outras classes.
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
    public Perfil getPerfil() { return perfil; }
}
