# Plano para três partes

O exercício é administrar contas de uma pequena equipe. O instrutor entra como administrador, cria uma gerente e mostra como o mesmo endpoint responde de forma diferente para cada perfil.

| Parte | Implementação | Como demonstrar |
| --- | --- | --- |
| 1 · API | Java 21, Spring Boot, REST, Spring Security, Hibernate/JPA, PostgreSQL, Flyway, Swagger, Docker Compose para o banco e testes | Criar uma gerente, entrar com ela e gerenciar um usuário pelo Swagger |
| 2 · Interface e integração | React, Redis e um segundo microsserviço que consome eventos de cadastro pelo Kafka | Observar um cadastro na interface, a leitura em cache e a chegada do evento |
| 3 · Entrega | Imagens Docker, Jenkins e Kubernetes local | Testar, construir e implantar a aplicação |

As partes 1 e 2 estão implementadas. A Parte 3 está planejada. Na primeira parte existe só uma aplicação Java e um banco. Na segunda, use o [roteiro de integração](parte-2.md).

## Como conduzir cada aula

Abra o diff do commit, peça que a turma preveja o comportamento e execute o exercício do índice. Use dados fictícios. Os commits iniciais mostram etapas de montagem. Para demonstrar o CRUD completo, use o último commit da Parte 1.

## Exercício final

Uma gerente tenta criar outra gerente. Peça à turma para localizar a autorização no Java, prever o código HTTP e conferir se o banco ficou inalterado. Depois repita como ADMIN.
