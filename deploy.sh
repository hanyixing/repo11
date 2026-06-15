#!/usr/bin/env bash
# Build and (re)deploy the Todo application stack via Docker Compose.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# --- Resolve prerequisites -------------------------------------------------
command -v docker >/dev/null 2>&1 || { echo "ERROR: Docker is not installed or not on PATH." >&2; exit 1; }

if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  COMPOSE="docker-compose"
else
  echo "ERROR: Docker Compose (v2 plugin or legacy binary) is required." >&2
  exit 1
fi

# --- Ensure an environment file exists (never commit real secrets) ---------
if [[ ! -f .env ]]; then
  echo "WARNING: .env not found - creating it from .env.example."
  echo "         Edit .env and set real credentials before deploying to production."
  cp .env.example .env
fi

echo ">> Building application image..."
$COMPOSE build

echo ">> Starting stack (detached)..."
$COMPOSE up -d

echo ">> Current status:"
$COMPOSE ps

echo ">> Deploy complete. The app will be reachable on http://localhost:${APP_PORT:-8080} once MySQL is healthy."
