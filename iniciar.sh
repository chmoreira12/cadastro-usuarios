#!/usr/bin/env bash
# Pare no primeiro erro e execute sempre na raiz do projeto.
set -euo pipefail
cd "$(dirname "$0")"

# Os modos de execução reutilizam o arquivo privado do aluno.
bash credenciais.sh

# No modo Docker, as ferramentas de compilação já estão nas imagens.
if [[ "${1:-}" == "docker" ]]; then
  docker compose up -d --build --wait
  echo "Abra http://127.0.0.1:5173 e use admin@cadastro.local com ADMIN_PASSWORD do .env."
  exit 0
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
