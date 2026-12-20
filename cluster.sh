#!/usr/bin/env bash
# Cria ou atualiza somente o laboratório local chamado cadastro.
set -euo pipefail
cd "$(dirname "$0")"
bash credenciais.sh

# Reaproveitamos os Dockerfiles e as tags definidos no Compose.
docker compose build api notificacoes web
if ! kind get clusters | grep -qx cadastro; then
  kind create cluster --name cadastro
fi
kind load docker-image cadastro-api:local cadastro-notificacoes:local cadastro-web:local --name cadastro

# Fixar o contexto evita aplicar os arquivos em outro cluster.
kube() {
  kubectl --context kind-cadastro --namespace cadastro "$@"
}
kubectl --context kind-cadastro create namespace cadastro --dry-run=client -o yaml | kube apply -f -
bash segredo.sh
kube apply -f k8s/config.yaml

# Aguardamos o banco, o Redis e o Kafka antes de iniciar as aplicações.
for servico in banco redis kafka; do
  kube apply -f "k8s/$servico.yaml"
done
for servico in banco redis kafka; do
  kube rollout status "deployment/$servico" --timeout=5m
done

# As tags locais permanecem iguais. Em uma nova aula, recriamos os Pods da aplicação.
for servico in api notificacoes web; do
  existente=$(kube get deployment "$servico" --ignore-not-found -o name)
  kube apply -f "k8s/$servico.yaml"
  if [[ -n "$existente" ]]; then
    kube rollout restart "deployment/$servico"
  fi
  kube rollout status "deployment/$servico" --timeout=5m
done

# Ctrl+C encerra apenas o acesso local. O cluster continua em execução.
echo "Abra http://127.0.0.1:5173 e entre com o administrador."
kube port-forward service/web 5173:8080
