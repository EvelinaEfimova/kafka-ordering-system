set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo ">> Stopping and removing all containers, networks, and volumes..."
docker compose down -v || true

echo ">> Pruning dangling docker volumes (confirming automatically)..."
docker volume prune -f || true

echo ">> Pruning unused docker networks..."
docker network prune -f || true

echo ">> Pruning unused docker images (only dangling, not in use)..."
docker image prune -f || true

echo ">> Docker cleanup done."
echo ">> Now rebuild and start fresh with: ./scripts/up.sh"
