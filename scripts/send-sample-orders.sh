set -euo pipefail

ORDERS_URL="${ORDERS_URL:-http://localhost:8081}"

has_jq() { command -v jq >/dev/null 2>&1; }

request() {
  local method="$1" path="$2" data="${3:-}"
  echo ">>> $method $path"
  if [[ -n "$data" ]]; then
    resp="$(curl -sS -w '\n%{http_code}' -X "$method" "$ORDERS_URL$path" \
      -H 'Content-Type: application/json' -d "$data")" || true
  else
    resp="$(curl -sS -w '\n%{http_code}' "$ORDERS_URL$path")" || true
  fi
  body="$(echo "$resp" | sed '$d')"
  code="$(echo "$resp" | tail -n1)"

  if has_jq; then echo "$body" | jq . 2>/dev/null || echo "$body"; else echo "$body"; fi
  echo "<<< HTTP $code"
  echo
}

echo ">> Sending sample orders to $ORDERS_URL ..."
request POST /api/orders '{"userId":"u1","amount":120.50,"orderId":"o-1001"}'
request POST /api/orders '{"userId":"u2","amount":42.00,"orderId":"o-1002"}'
request POST /api/orders '{"userId":"u3","amount":-1,"orderId":"o-bad"}'

echo ">> Check statuses:"
request GET /api/orders/o-1001/status
request GET /api/orders/o-1002/status
request GET /api/orders/o-bad/status

cat <<'TIP'
Tip:
  - Watch logs in another terminal:
      ./scripts/logs.sh -f
  - Tune failure rates in .env:
      PAYMENT_FAIL_RATE=0
      SHIPPING_FAIL_RATE=0
TIP
