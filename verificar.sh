#!/usr/bin/env bash
# Sonda de leitura. Funciona com Vite, Compose e o port-forward do kind.
set -euo pipefail
cd "$(dirname "$0")"
url=http://127.0.0.1:5173

# Primeiro verificamos o HTML e a proteção da rota antes de enviar credenciais.
curl -fsS "$url/" | grep -q 'id="root"'
status=$(curl -sS -o /dev/null -w '%{http_code}' "$url/api/me")
if [[ "$status" != 401 ]]; then
  echo "A rota /api/me retornou $status sem login. Esperávamos 401." >&2
  exit 1
fi

# Enviamos a credencial pelo fluxo de entrada, sem incluí-la nos argumentos do curl.
senha=$(sed -n 's/^ADMIN_PASSWORD=//p' .env)
cabecalho=$(printf 'admin@cadastro.local:%s' "$senha" | base64 | tr -d '\n')
printf 'Authorization: Basic %s\n' "$cabecalho" |
  curl -fsS -H @- "$url/api/me" | grep -q '"perfil":"ADMIN"'
echo "Interface, proteção da API e acesso do administrador verificados."
