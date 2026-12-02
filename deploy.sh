#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if ! docker info > /dev/null 2>&1; then
    echo "ERRO: Docker Desktop não está em execução."
    exit 1
fi

SERVICE="desafio-tecnico-backend"
COMPOSE_FILE="$ROOT_DIR/docker-compose.yaml"
ENV_FILE="$ROOT_DIR/.env"

echo "Iniciando deploy de $SERVICE..."


 if ! docker info >/dev/null 2>&1; then
     echo "ERRO: Docker Desktop não está em execução."
     exit 1
 fi

if ! docker compose version >/dev/null 2>&1; then
    echo "ERRO: Docker Compose não está disponível."
    exit 1
fi

if [[ ! -f "$COMPOSE_FILE" ]]; then
    echo "ERRO: docker-compose.yaml não encontrado."
    exit 1
fi

if [[ ! -f "$ENV_FILE" ]]; then
    echo "ERRO: Arquivo .env não encontrado."
    exit 1
fi

echo ""
echo "Construindo e atualizando $SERVICE..."


docker compose \
    --env-file "$ENV_FILE" \
    -f "$COMPOSE_FILE" \
    up -d --build --force-recreate "$SERVICE"
echo ""
echo "Deploy de $SERVICE concluído!"

echo ""
echo "Containers em execução:"

docker compose \
    --env-file "$ENV_FILE" \
    -f "$COMPOSE_FILE" \
    ps
