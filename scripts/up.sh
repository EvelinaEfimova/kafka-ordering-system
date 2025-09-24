set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f ".env" ]]; then
  echo "ERROR: .env not found in project root. Create it first." >&2
  exit 1
fi

echo ">> Building project (jar files)..."
./scripts/build-all.sh

echo ">> Starting docker-compose..."
docker compose up --build
