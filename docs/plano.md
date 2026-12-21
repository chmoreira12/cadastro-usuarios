# Plano para três partes

O exercício é administrar contas de uma pequena equipe. O instrutor entra como administrador, cria uma gerente e mostra como o mesmo endpoint responde de forma diferente para cada perfil.

| Parte | Implementação | Como demonstrar |
| --- | --- | --- |
| 1 · API | Java 21, Spring Boot, REST, Spring Security, Hibernate/JPA, PostgreSQL, Flyway, Swagger, Docker Compose para o banco e testes | Criar uma gerente, entrar com ela e gerenciar um usuário pelo Swagger |
| 2 · Interface e integração | React, Redis e um segundo microsserviço que consome eventos de cadastro pelo Kafka | Observar um cadastro na interface, a leitura em cache e a chegada do evento |
| 3 · Entrega | Imagens Docker, Jenkins e Kubernetes local | Testar, construir e implantar a aplicação |

## Sequência das aulas

- **01 a 29** · Explore a API no Swagger. [Versão da Parte 1](https://github.com/chmoreira12/cadastro-usuarios/tree/b0f695ee4b56e5e86a8917fab1c2e417120c1e49).
- **30 a 52** · Siga o [roteiro de integração](parte-2.md). [Versão da Parte 2](https://github.com/chmoreira12/cadastro-usuarios/tree/e35caaf9750f140cfb6f614a539c908b73a681d7).
- **53 a 77** · Estude [Docker e Kubernetes](parte-3.md) e configure o [Jenkins](jenkins.md).

Os exemplos escritos para as aulas têm comentários em português. Arquivos gerados, como o Maven Wrapper e o lockfile do npm, preservam o formato das ferramentas.

## Como conduzir cada aula

Abra o diff do commit, peça que a turma preveja o comportamento e execute o exercício do índice. Use dados fictícios. Os commits iniciais mostram etapas de montagem. Para demonstrar o CRUD pelo Swagger, use a versão da Parte 1. Para mostrar a interface e as integrações, use a versão final.

## Exercício final

Uma gerente tenta criar outra gerente. Peça à turma para localizar a autorização no Java, prever o código HTTP e conferir se o banco ficou inalterado. Depois repita como ADMIN.
