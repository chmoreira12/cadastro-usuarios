# Parte 2 · Do formulário à notificação

Siga os [comandos de inicialização](../README.md) e use dados fictícios. A interface em 5173 usa o proxy do Vite para chamar a API em 8080. O PostgreSQL usa 5434, o Redis usa 6379 e o Kafka usa 9092. O consumidor dispensa porta HTTP.

## Experimento 1 · Um formulário, dois perfis

1. Entre como administrador e clique em **Nova conta**. Crie Ana com o perfil GERENTE. Anote o e-mail e a senha de teste.
2. Observe o terminal do consumidor. O log deve mostrar **Boas-vindas à conta** e o ID criado. A notificação é simulada e não envia e-mail.
3. Clique em **Sair** e entre como Ana. Em **Nova conta**, confirme que só existe a opção USUARIO. Crie Bruno.
4. Edite o nome de Bruno. Na aba Rede do navegador, examine o corpo do PUT. Somente nome e e-mail devem aparecer.
5. Entre como Bruno. Confira que ele vê o próprio perfil. Volte à conta de Ana e exclua Bruno. O DELETE retorna 204. Só os dois cadastros geram boas-vindas.

Atualizar a página limpa a sessão React. Use **Atualizar** dentro do painel para buscar a lista mantendo o login. O menu acompanha o perfil e o Spring Security valida cada requisição.

## Experimento 2 · De onde veio a lista?

Abra dois navegadores ou uma janela anônima e mantenha o administrador e a gerente conectados. Clique em **Atualizar** nas duas telas e use um terminal na raiz do projeto.

```bash
# Procure uma chave para cada perfil.
docker compose exec redis redis-cli --scan --pattern 'contas::*'
# Confira o tempo restante em segundos e o conteúdo de uma lista.
docker compose exec redis redis-cli TTL contas::ADMIN
docker compose exec redis redis-cli --raw GET contas::GERENTE
```

As listas expiram em 60 segundos. Edite uma conta como gerente e repita o comando de busca. A escrita remove as duas chaves e a tela recarrega a lista do gerente. O administrador recupera a sua na próxima consulta. A autenticação continua consultando o banco.

## Experimento 3 · Entrega assíncrona

Pare apenas o consumidor com Ctrl+C. Cadastre outra conta pela interface. Reinicie o consumidor e procure o ID no log. O grupo boas-vindas retoma a leitura pelo último ponto registrado. Para examinar os registros disponíveis diretamente no broker, execute o comando abaixo e interrompa com Ctrl+C.

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server 127.0.0.1:9092 --topic conta-criada --from-beginning
```

O evento carrega apenas o ID. O envio ocorre após o commit. Se o próprio Kafka estiver indisponível, a API registra o erro e a mensagem pode ser perdida. O laboratório não mantém uma fila de reenvio no banco. Recriar o contêiner Kafka pode apagar o histórico.

## Conferir os testes

```bash
# Na raiz, com Docker ativo para o PostgreSQL descartável.
./mvnw clean verify
./mvnw -f notificacoes/pom.xml package
# A partir de frontend, com as dependências instaladas.
cd frontend
npm test
npm run build
```

IntegracoesIT usa o PostgreSQL, um cache em memória e um produtor simulado. Os experimentos acima exercitam o Redis e o Kafka reais.

## Encerrar

Pressione Ctrl+C nos três terminais. Na raiz, execute `docker compose down`. Preserve o volume do PostgreSQL e o arquivo `.env` para reutilizar as credenciais.
