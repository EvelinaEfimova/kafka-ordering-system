set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

SERVICES=(
  orders-service
  payment-service
  shipping-service
  notifications-service
)

if [[ "${1:-}" == "-f" || "${1:-}" == "--follow" ]]; then
  echo ">> Following logs for all services..."
  docker compose logs -f "${SERVICES[@]}"
  exit 0
fi

echo ">> Last 200 lines for each service:"
for S in "${SERVICES[@]}"; do
  echo "==================== $S ===================="
  docker compose logs --no-color --tail=200 "$S" || true
  echo
done

echo ">> To follow logs: ./scripts/logs.sh -f"
