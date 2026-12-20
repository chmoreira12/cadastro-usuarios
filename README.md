# Cadastro de usuários

Projeto de cadastro de usuários para instrução dos novos estagiários. Cada commit numerado implementa uma aula com código comentado e exercício.

[Índice das aulas](docs/README.md) · [Plano do curso](docs/plano.md)

## Quem pode fazer o quê?

| Ação | ADMIN | GERENTE | USUARIO |
| --- | --- | --- | --- |
| Consultar o próprio perfil | Sim | Sim | Sim |
| Criar, listar, consultar, editar e excluir usuários comuns | Sim | Sim | Não |
| Criar, listar, consultar, editar e excluir gerentes | Sim | Não | Não |
| Criar outro ADMIN, alterar ou excluir o ADMIN inicial | Não | Não | Não |

O cadastro exige autenticação. Cada conta recebe uma senha na criação. A edição altera nome e e-mail e preserva senha e perfil. A listagem mostra somente as contas que o solicitante pode gerenciar.
