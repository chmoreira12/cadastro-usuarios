#!/usr/bin/env bash
# Pare no primeiro erro e execute sempre na raiz do projeto.
set -euo pipefail
cd "$(dirname "$0")"

# Cada aluno tem suas próprias senhas. Preserve o arquivo nos próximos usos.
if [[ ! -f .env ]]; then
  umask 077
  printf 'DB_PASSWORD=%s\nADMIN_PASSWORD=%s\n' "$(openssl rand -hex 16)" "$(openssl rand -hex 10)" > .env
fi

# O Compose e o Spring leem o mesmo .env.
# O argumento completo ativa as integrações sem mudar a aula original.
if [[ "${1:-}" == "completo" ]]; then
  docker compose up -d --wait banco redis kafka
  export SPRING_PROFILES_ACTIVE=integracoes
else
  docker compose up -d --wait banco
fi
echo "Login inicial: admin@cadastro.local. Consulte ADMIN_PASSWORD no arquivo .env."
./mvnw spring-boot:run
