#!/usr/bin/env bash
# Start the Todo application stack (uses existing images, no rebuild).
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

if [[ ! -f .env ]]; then
  echo "WARNING: .env not found - creating it from .env.example."
  cp .env.example .env
fi

echo ">> Starting Todo stack..."
$COMPOSE up -d

echo ">> Current status:"
$COMPOSE ps
