# Cadastro de usuários

Projeto de cadastro de usuários para instrução dos novos estagiários. Cada commit numerado implementa uma aula com código comentado e exercício.

[Índice das aulas](docs/README.md) · [Plano do curso](docs/plano.md)

## Comece aqui · sistema completo no Ubuntu

Instale Git, Bash, OpenSSL e Docker com Compose v2 e BuildKit. Verifique `docker info` e `docker compose version`. A primeira execução baixa as imagens e dependências.

```bash
git clone https://github.com/chmoreira12/cadastro-usuarios.git
cd cadastro-usuarios
bash iniciar.sh docker
```

Se você já clonou o projeto, entre na pasta, encerre os processos anteriores, execute `git pull --ff-only` e depois `bash iniciar.sh docker`.

Abra [o painel](http://127.0.0.1:5173). Entre com **admin@cadastro.local**. Para encontrar a senha, rode `grep '^ADMIN_PASSWORD=' .env` em um terminal privado e copie apenas o valor depois de `=`. O administrador já existe no primeiro acesso. O modo Docker preserva o volume do banco usado no desenvolvimento.

| Objetivo | Como iniciar | Material |
| --- | --- | --- |
| Usar o sistema completo em contêineres | `bash iniciar.sh docker` | [Compose e diagnóstico](docs/parte-3.md) |
| Modificar o código e acompanhar os logs | `bash iniciar.sh completo` e mais dois terminais conforme abaixo | [Experimentos com React, Redis e Kafka](docs/parte-2.md) |
| Estudar Kubernetes localmente | `bash cluster.sh` com kind e kubectl | [Guia do cluster](docs/parte-3.md#kubernetes-com-kind) |
| Estudar integração contínua | Configurar o job do repositório | [Jenkins](docs/jenkins.md) |

Execute um modo por vez. Teste o painel com `bash verificar.sh` quando ele estiver no ar. Para encerrar o Compose, use `docker compose down`. O laboratório usa HTTP Basic em ambiente local e dados fictícios.

## Rodar a Parte 2 com a interface React

Com o repositório clonado, use os pré-requisitos da Parte 1 e Node.js 24 com npm. Abra três terminais na raiz do projeto. Se a API da Parte 1 estiver rodando, encerre-a com Ctrl+C antes de iniciar o modo completo.

**Terminal 1 · PostgreSQL, Redis, Kafka e API**

```bash
bash iniciar.sh completo
```

**Terminal 2 · Consumidor de notificações**

```bash
./mvnw -f notificacoes/pom.xml spring-boot:run
```

**Terminal 3 · Interface React**

```bash
grep '^ADMIN_PASSWORD=' .env
cd frontend
npm ci
npm run dev
```

Abra [a interface local](http://127.0.0.1:5173) e entre com `admin@cadastro.local` e o valor após o sinal de igual. O script preserva o administrador da Parte 1. Mantenha a senha fora da projeção em sala.

Acompanhe o [roteiro da Parte 2](docs/parte-2.md) para observar as chaves do Redis, o evento no Kafka e as boas-vindas no terminal.

## Quem pode fazer o quê?

| Ação | ADMIN | GERENTE | USUARIO |
| --- | --- | --- | --- |
| Consultar o próprio perfil | Sim | Sim | Sim |
| Criar, listar, consultar, editar e excluir usuários comuns | Sim | Sim | Não |
| Criar, listar, consultar, editar e excluir gerentes | Sim | Não | Não |
| Criar outro ADMIN, alterar ou excluir o ADMIN inicial | Não | Não | Não |

O cadastro exige autenticação. Cada conta recebe uma senha na criação. A edição altera nome e e-mail e preserva senha e perfil. A listagem mostra somente as contas que o solicitante pode gerenciar.

## Rodar a Parte 1 no Ubuntu

Use Git, JDK 21, Bash, OpenSSL, curl, unzip e Docker com Compose v2 que aceite `--wait`. Reserve as portas 5434 e 8080. O primeiro uso baixa o Maven pelo Wrapper, as dependências e a imagem do PostgreSQL.

```bash
git clone https://github.com/chmoreira12/cadastro-usuarios.git
cd cadastro-usuarios
bash iniciar.sh
```

O script gera senhas locais no primeiro uso, sobe o PostgreSQL e inicia a API. O Flyway prepara as tabelas. A aplicação cria o administrador automaticamente no banco novo e guarda o hash da senha com BCrypt.

### Entrar como administrador

1. Em outro terminal, na pasta do projeto, execute `grep '^ADMIN_PASSWORD=' .env`. Copie somente o valor depois do sinal de igual.
2. Abra o [Swagger](http://127.0.0.1:8080/swagger-ui/index.html). Clique em **Authorize**, informe `admin@cadastro.local` e a senha copiada. Clique em **Authorize** e **Close**.
3. Abra `GET /api/me`, clique em **Try it out** e **Execute**. Confira o perfil `ADMIN`. O Swagger envia as credenciais por HTTP Basic a cada requisição. Use apenas no ambiente local.
4. Experimente `GET /api/usuarios`. A lista começa vazia porque o administrador fica fora do CRUD.

Mantenha o arquivo `.env` privado e junto do banco original. Alterar o arquivo não redefine a senha de uma conta existente.

### Demonstração em sala

Como administrador, execute `POST /api/usuarios` com dados fictícios. Troque a senha de exemplo por uma senha de teste sua.

```json
{
  "nome": "Ana Lima",
  "email": "ana@example.com",
  "senha": "Exemplo123",
  "perfil": "GERENTE"
}
```

1. Confira o status 201. Em **Authorize**, use **Logout** e entre com a conta de Ana. Confirme a troca em `GET /api/me`.
2. Repita o POST com outro nome e outro e-mail, mantendo `GERENTE`. O resultado esperado é 403. Troque o perfil para `USUARIO` e repita. Anote o ID retornado.
3. Liste as contas em `GET /api/usuarios`. Use o ID em `GET /api/usuarios/{id}` para consultar o usuário criado.
4. Execute `PUT /api/usuarios/{id}` com `{"nome":"Rui Lima","email":"rui@example.com"}`. Confira os dois campos na resposta.
5. Execute `DELETE /api/usuarios/{id}` apenas com a conta de teste. A exclusão é definitiva. Confira o status 204 e repita a consulta por ID para observar o 404.

### Testar e encerrar

- `./mvnw test` roda os testes unitários sem banco.
- `./mvnw clean verify` inclui os testes de integração com PostgreSQL descartável via Testcontainers. Deixe o Docker ativo.
- Para encerrar, pressione Ctrl+C no terminal da API e execute `docker compose down`. O volume preserva os dados. Para voltar, execute `bash iniciar.sh`.
