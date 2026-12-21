# Parte 3 · Entrega do laboratório

## Docker Compose

Na raiz, rode `bash iniciar.sh docker`. Deixe livres as portas 5173, 8080, 5434, 6379 e 9092. Os seis serviços são web, api, notificacoes, banco, redis e kafka. O script aguarda as sondas do Compose. O consumidor roda sem porta HTTP e sua atividade aparece nos logs.

```bash
# Confira os processos e teste o acesso usando curl e base64.
docker compose ps
bash verificar.sh
curl http://127.0.0.1:8080/actuator/health/readiness

# Acompanhe este terminal ao criar uma conta. Ctrl+C sai dos logs.
docker compose logs -f notificacoes
```

Abra [o painel](http://127.0.0.1:5173) ou [o Swagger](http://127.0.0.1:8080/swagger-ui/index.html). Use os [experimentos da Parte 2](parte-2.md). Para simular a pausa do consumidor no Compose use `docker compose stop notificacoes` e depois `docker compose start notificacoes`.

### Diagnóstico

- **Porta ocupada**. Pare os processos do modo anterior. O Vite e o Nginx usam 5173 na máquina.
- **Falha ao baixar dependências**. Confira a rede e repita `bash iniciar.sh docker`. O BuildKit mantém um cache local das dependências Maven. Use `docker compose build api` para isolar a compilação.
- **Kafka encerra com `UnknownHostException` em `ListenerInfo.withWildcardHostnamesResolved`**. No broker KRaft de nó único, o controlador usa `127.0.0.1:9093` para evitar depender da resolução do hostname local. Atualize o repositório e rode `bash iniciar.sh docker` novamente. Confira `docker compose logs --tail=100 kafka`. O volume do PostgreSQL pode ser preservado.
- **API indisponível**. Consulte `docker compose logs --tail=80 api banco redis kafka`. A sonda readiness inclui PostgreSQL e Redis. Acompanhe os logs de notificacoes para verificar o Kafka.
- **Senha recusada**. Verifique se preservou o .env da primeira inicialização do banco e se está usando o ambiente esperado. A senha inicial só é aplicada quando o administrador ainda não existe.

Para mudar de modo, execute `docker compose down`. Esse comando conserva o volume de usuários. O histórico do Kafka e o cache são descartáveis. Mantenha o .env privado.

## Kubernetes com kind

Use Docker, Compose v2, Bash, OpenSSL, kind e kubectl. Reserve o nome de cluster **cadastro** para o laboratório. O script reutiliza um cluster kind com esse nome, atualiza seus recursos no namespace cadastro e carrega as imagens locais. Criar o cluster pode mudar o contexto atual do kubectl. Consulte `kubectl config current-context` antes e depois.

```bash
# Na raiz do projeto, com a porta 5173 livre.
bash cluster.sh
```

O script cria os ConfigMaps, gera o Secret a partir do .env e aplica os Deployments e Services. O PostgreSQL usa um PVC. Este banco começa independente do Compose. O Nginx acessa a API pelo DNS interno. Mantenha o terminal do port-forward aberto e acesse [o painel](http://127.0.0.1:5173) com o administrador.

```bash
# Em um segundo terminal, confira o estado e observe as boas-vindas.
bash verificar.sh
kubectl --context kind-cadastro -n cadastro get pods,svc,pvc
kubectl --context kind-cadastro -n cadastro logs -f deploy/notificacoes
```

Para diagnosticar um Pod, use `kubectl --context kind-cadastro -n cadastro describe pods` e `kubectl --context kind-cadastro -n cadastro logs deploy/api`. Se uma imagem externa falhar, confira a rede e os eventos exibidos pelo describe.

Ctrl+C no primeiro terminal encerra o encaminhamento. Para retomá-lo sem recompilar, execute `kubectl --context kind-cadastro -n cadastro port-forward service/web 5173:8080`. Para reconstruir após mudar o código, execute `bash cluster.sh` novamente.

**Remoção definitiva**. Só execute `kind delete cluster --name cadastro` se quiser destruir o cluster inteiro, inclusive o banco local e outros recursos que estiverem nele.

## Aula final

1. Crie uma gerente e um usuário pela interface. Compare as permissões.
2. Localize a mensagem no consumidor e a lista no Redis.
3. Compare a rede do Compose com os Services do kind. Por que o Nginx consegue usar o mesmo nome api nos dois ambientes?
4. Abra o [pipeline Jenkins](jenkins.md) e identifique qual estágio impediria a construção das imagens se o teste de autorização falhasse.
