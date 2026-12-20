#!/usr/bin/env bash
# Destino fixo para não alterar o cluster atual do aluno.
set -euo pipefail
cd "$(dirname "$0")"
bash credenciais.sh

# Somente as duas variáveis necessárias entram no Secret pelo fluxo de entrada.
grep -E '^(DB_PASSWORD|ADMIN_PASSWORD)=' .env |
  kubectl --context kind-cadastro -n cadastro create secret generic credenciais \
    --from-env-file=/dev/stdin --dry-run=client -o yaml |
  kubectl --context kind-cadastro -n cadastro apply -f -
