#!/usr/bin/env bash
# Stop the Todo application stack.
#   ./stop.sh        -> stop containers, KEEP data volumes
#   ./stop.sh -v     -> stop containers and REMOVE data volumes (data is lost)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

command -v docker >/dev/null 2>&1 || { echo "ERROR: Docker is not installed or not on PATH." >&2; exit 1; }

if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  COMPOSE="docker-compose"
else
  echo "ERROR: Docker Compose (v2 plugin or legacy binary) is required." >&2
  exit 1
fi

if [[ "${1:-}" == "-v" || "${1:-}" == "--volumes" ]]; then
  echo ">> Stopping stack and REMOVING data volumes..."
  $COMPOSE down -v
else
  echo ">> Stopping stack (data volumes preserved)..."
  $COMPOSE down
fi

echo ">> Stack stopped."
