# SaaS Billing Platform - Tenant Service

## Overview

This service is part of the SaaS Billing Platform and is responsible for managing tenants. It is a Spring Boot application written in Java.

## Technologies Used

*   **Framework**: Spring Boot
*   **Language**: Java 25
*   **Database**: PostgreSQL with Spring Data JPA and Flyway for migrations
*   **Security**: Spring Security with JWT for authentication
*   **Web**: Spring Web
*   **Validation**: Spring Boot Starter Validation
*   **Observability**: Spring Boot Actuator
*   **Development**: Spring Boot DevTools, Lombok

## Getting Started

### Prerequisites

*   Java 25
*   Gradle
*   PostgreSQL

### Building the project

To build the project, run the following command:

```bash
./gradlew build
```

### Running the project

To run the project, you can use the following command:

```bash
./gradlew bootRun
```

The application will be available at `http://localhost:8080`.

## API Endpoints

Details about the API endpoints can be found in the API documentation.

```curl
curl -X POST "http://localhost:8081/api/v1/auth/login?tenantId=b251d0a4-f099-45a0-966b-35dcc97197de" \
-H "Content-Type: application/json" \
-d '{
  "email": "owner@acme.com",
  "password": "password123"
}'
```

```curl
curl -X POST http://localhost:8081/api/v1/tenants/register \
-H "Content-Type: application/json" \
-d '{
  "name": "Acme Corp",
  "slug": "acme",
  "email": "owner@acme.com",
  "password": "password123",
  "fullName": "John Doe"
}'
```

```curl
curl -X GET http://localhost:8081/api/v1/tenants/<tenantId> \
     -H "Authorization: BearereyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJvd25lckBhY21lLmNvbSIsInRlbmFudElkIjoiZjE4YzZhZGUtYjFkMC00ZDNhLWE1NmQtNGU5Zjc5ZTY2NzU1Iiwicm9sZSI6Ik9XTkVSIiwiaWF0IjoxNzczNzQ3MTI3LCJleHAiOjE3NzM4MzM1Mjd9.4WD1DCu5xtILkzu-lP1Ri4bqVz72hT-sUZCjORTSKiU"
```

```json
{"id":"f18c6ade-b1d0-4d3a-a56d-4e9f79e66755","name":"Acme Corp","slug":"acme","email":"owner@acme.com","status":"ACTIVE","createdAt":"2026-03-17T11:32:07.773181Z"}
```

### Test data insertion
```curl
curl -X POST http://localhost:8081/api/v1/tenants/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gamma Ltd",
    "slug": "gamma",
    "email": "owner@gamma.com",
    "password": "password123",
    "fullName": "Alice Wong"
  }'
  ```

#### Subscribing trial to tenant
Replace `<your-tenant-id>` with the actual UUID.
```curl
curl -X POST http://localhost:8082/api/v1/subscriptions/trial/$TENANT_ID
    -H "Authorization: Bearer $TOKEN"
```

#### Send a mock trial.expired event directly to Kafka
Replace `<your-tenant-id>` with the actual UUID.
```curl
kafka-console-producer \
--broker-list localhost:9092 \
--topic trial.expired << EOF
{"tenantId":"<your-tenant-id>","expiredAt":"2026-03-17T14:00:00Z","eventType":"TRIAL_EXPIRED"}
EOF
```

### Step 4 — Watch the notification-service console

Immediately after sending the Kafka message, you should see this in the notification-service logs:

```text
INFO  TrialExpiredConsumer - Received trial.expired event for tenant: <tenantId>
INFO  TrialExpiredConsumer - [MOCK NOTIFICATION]
                             To: tenant <tenantId>
                             Subject: Your 14-day trial has expired
                             Body: Upgrade to PRO or ENTERPRISE to continue using the platform.
```

## API Testing

The `test-api.sh` script provides a comprehensive way to test the API endpoints.

### Usage

```bash
chmod +x test-api.sh
./test-api.sh
```

### Prerequisites

*   `brew services start redis`
*   `brew services start kafka`
*   All 5 services running:
    *   `./gradlew :tenant-service:bootRun` (8081)
    *   `./gradlew :billing-service:bootRun` (8082)
    *   `./gradlew :payment-service:bootRun` (8083)
    *   `./gradlew :notification-service:bootRun` (8084)
    *   `./gradlew :api-gateway:bootRun` (8080)

*   macOS, Java 25, Gradle, and Homebrew
*   Homebrew `redis` and `kafka` formulas
*   PostgreSQL installed via Homebrew or Postgres.app

Start the database, queue, cache, and all five application services with:

```bash
./run-local.sh
```

The script creates the `saas_billing` database if it does not exist and waits
for each service to listen on its configured port. It uses the current macOS
username and an empty PostgreSQL password by default; set `DB_USERNAME` and
`DB_PASSWORD` if your local PostgreSQL uses different credentials. Set
`JWT_SECRET` to a Base64-encoded key to override the development-only default.
Press Ctrl+C to stop the application services and any Homebrew services the
script started. Postgres.app is left open if the script had to launch it.
Application logs are written under the system temporary directory.

Once the gateway is available at `http://localhost:8080`, run `./test-api.sh`
in another terminal.

### test-api.sh script content

```bash
#!/bin/bash
# =============================================================================
# SaaS Billing Platform — Full API Test Script
# All requests go through the API Gateway on port 8080
#
# Usage:
#   chmod +x test-api.sh
#   ./test-api.sh
#
# Prerequisites:
#   brew services start redis
#   brew services start kafka
#   All 5 services running:
#     ./gradlew :tenant-service:bootRun       (8081)
#     ./gradlew :billing-service:bootRun      (8082)
#     ./gradlew :payment-service:bootRun      (8083)
#     ./gradlew :notification-service:bootRun (8084)
#     ./gradlew :api-gateway:bootRun          (8080)
# or
#   ./run-local.sh in another terminal
# =============================================================================

# --- Execution Control ---
STOP_AFTER=${1:-0}  # Capture first argument, default to 0 (run all)
CURRENT_EXE_COUNT=0
# -------------------------

BASE="http://localhost:8080"
DIVIDER="─────────────────────────────────────────────────────────"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BOLD='\033[1m'
RESET='\033[0m'

pass()    { echo -e "${GREEN}✓ PASS${RESET} — $1" >&2; }
fail()    { echo -e "${RED}✗ FAIL${RESET} — $1" >&2; }
info()    { echo -e "${CYAN}ℹ${RESET}  $1" >&2; }
section() {
  echo "" >&2
  echo -e "${BOLD}${YELLOW}$DIVIDER${RESET}" >&2
  echo -e "${BOLD}${YELLOW}  $1${RESET}" >&2
  echo -e "${BOLD}${YELLOW}$DIVIDER${RESET}" >&2
}

# ------------------------------------------------------------------------------
# req <label> <expected_http_status> [curl args...]
# Runs the request, pretty-prints JSON, asserts status, echoes raw body.
# ------------------------------------------------------------------------------
req() {
  local label="$1"; shift
  local expected="$1"; shift

  # Check if we should break based on the parameter
  if [ "$STOP_AFTER" -ne 0 ] && [ "$CURRENT_EXE_COUNT" -ge "$STOP_AFTER" ]; then
    echo -e "\n${YELLOW}Stopping execution: Reached limit of $STOP_AFTER requests.${RESET}" >&2
    exit 0
  fi

  echo "" >&2
  echo -e "${BOLD}▶ $label${RESET}" >&2
  local raw body status
  raw=$(curl -s -w "\n__STATUS__%{http_code}" "$@")
  body=$(echo "$raw" | sed '$d')
  status=$(echo "$raw" | tail -1 | sed 's/__STATUS__//')
  
  # Pretty print to stderr so it shows on screen but isn't captured in variables
  echo "$body" | python3 -m json.tool >&2 2>/dev/null || echo "$body" >&2

  if [ "$status" = "$expected" ]; then
    pass "HTTP $status"
  else
    fail "Expected HTTP $expected — got HTTP $status"
  fi

  # Increment the counter after a successful or failed request execution
  CURRENT_EXE_COUNT=$((CURRENT_EXE_COUNT + 1))
  echo "$body" # This is the ONLY thing sent to stdout
}

# =============================================================================
section "0. GATEWAY HEALTH & ROUTES"
# =============================================================================

req "Gateway health" "200" "$BASE/actuator/health"

echo ""
info "Registered gateway routes:"
curl -s "$BASE/actuator/gateway/routes" | jq | python3 -m json.tool 2>/dev/null \
  || info "Routes endpoint not available — check management.endpoint.gateway.enabled=true"

# =============================================================================
section "1. TENANT — Register  (POST /tenants/register)  [PUBLIC]"
# =============================================================================

#SLUG="acme-$(date +%s)"
#EMAIL="admin-${SLUG}@acme.com"

SLUG=acme-1774793212
EMAIL=admin-acme-1774793212@acme.com
info "slug=$SLUG  email=$EMAIL"
TENANT_ID=db1140cb-008c-42e9-bb02-50cb35d6ae43

#REGISTER_BODY=$(req "201 — Register new tenant" "201" \
#  -X POST "$BASE/tenants/register" \
#  -H "Content-Type: application/json" \
#  -d "{
#        \"name\": \"$SLUG Corp\",
#        \"slug\": \"$SLUG\",
#        \"email\": \"$EMAIL\",
#        \"password\": \"Password123!\",
#        \"fullname\": \"Acme Admin\"
#      }")
#
#TENANT_ID=$(echo "$REGISTER_BODY" | jq -r '.tenantId')
#
#if [ -z "$TENANT_ID" ]; then
#  echo -e "${RED}✗ TENANT_ID not found in response. Raw: $REGISTER_BODY${RESET}"
#  echo "  Likely cause: /tenants/register is missing from JwtAuthenticationFilter.PUBLIC_PATHS"
#  exit 1
#fi
info "TENANT_ID = $TENANT_ID"

# Error cases
req "409 — Duplicate slug" "409" \
  -X POST "$BASE/tenants/register" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"$SLUG Corp\",\"slug\":\"$SLUG\",\"email\":\"$EMAIL\",\"password\":\"Password123!\",\"fullname\":\"Acme Admin\"}"

req "422 — Blank tenantName" "422" \
  -X POST "$BASE/tenants/register" \
  -H "Content-Type: application/json" \
  -d "{\"tenantName\":\"\",\"slug\":\"s\",\"adminEmail\":\"e@e.com\",\"adminPassword\":\"p\",\"adminFullName\":\"F\"}"

req "400 — Empty body" "400" \
  -X POST "$BASE/tenants/register" \
  -H "Content-Type: application/json" \
  -d ""

# =============================================================================
section "2. AUTH — Login  (POST /auth/login)  [PUBLIC]"
# =============================================================================

LOGIN_BODY=$(req "200 — Login with valid credentials" "200" \
  -X POST "$BASE/auth/login?tenantId=$TENANT_ID" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"Password123!\"}")


JWT=$(echo "$LOGIN_BODY" | jq -r '.token // .accessToken // .access_token // .jwt')

#JWT=$(echo "$LOGIN_BODY" | python3 -c "
#import sys, json
#try:
#    d = json.load(sys.stdin)
#    for k in ['token','accessToken','access_token','jwt']:
#        if k in d: print(d[k]); break
#except: pass
#" 2>/dev/null)
#
#if [ -z "$JWT" ]; then
#  echo -e "${RED}✗ JWT not found. Raw: $LOGIN_BODY${RESET}"
#  exit 1
#fi
#info "JWT = ${JWT:0:60}..."
AUTH="Authorization: Bearer $JWT"

req "401 — Wrong password" "401" \
  -X POST "$BASE/auth/login?tenantId=$TENANT_ID" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"WrongPass!\"}"

req "400 — Missing tenantId query param" "400" \
  -X POST "$BASE/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"Password123!\"}"

# =============================================================================
section "3. SECURITY — JWT Validation at Gateway"
# =============================================================================

req "401 — No Authorization header" "401" \
  "$BASE/plans"

req "401 — Malformed Bearer token" "401" \
  "$BASE/plans" -H "Authorization: Bearer not.a.real.token"

req "401 — Garbage JWT (bad signature)" "401" \
  "$BASE/plans" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0IiwiZXhwIjoxfQ.badsig"

info "Spoofed X-Tenant-Id (no JWT) — gateway strips this header before forwarding"
STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/plans" \
  -H "X-Tenant-Id: 00000000-0000-0000-0000-000000000001")
[ "$STATUS" = "401" ] && pass "HTTP 401 — Spoofed header rejected" \
                       || fail "Expected 401 — got $STATUS"

# =============================================================================
section "4. TENANT — Get Tenant  (GET /tenants/{id})"
# =============================================================================

echo "$AUTH"
req "200 — Get own tenant" "200" \
  "$BASE/tenants/$TENANT_ID" -H "$AUTH"

req "404 — Unknown tenant UUID" "404" \
  "$BASE/tenants/00000000-0000-0000-0000-000000000001" -H "$AUTH"

req "400 — Invalid UUID path param" "400" \
  "$BASE/tenants/not-a-uuid" -H "$AUTH"

req "401 — No token" "401" \
  "$BASE/tenants/$TENANT_ID"


# =============================================================================
section "5. PLANS — List Plans  (GET /plans)"
# =============================================================================

PLANS_BODY=$(req "200 — List all plans" "200" \
  "$BASE/plans" -H "$AUTH")

extract_plan() {
  local name="$1"
  echo "$PLANS_BODY" | jq -r --arg name "$name" '
    (if type == "array" then . else .plans // .content // [] end)[] 
    | select(.name | ascii_upcase == ($name | ascii_upcase)) 
    | .id'
}

FREE_PLAN_ID=$(extract_plan "FREE")
PRO_PLAN_ID=$(extract_plan "PRO")
ENTERPRISE_PLAN_ID=$(extract_plan "ENTERPRISE")

info "FREE       = $FREE_PLAN_ID"
info "PRO        = $PRO_PLAN_ID"
info "ENTERPRISE = $ENTERPRISE_PLAN_ID"

[ -z "$FREE_PLAN_ID" ] && echo -e "${RED}✗ FREE plan ID missing${RESET}"
[ -z "$PRO_PLAN_ID" ]  && echo -e "${RED}✗ PRO plan ID missing${RESET}"

req "401 — No token on plans" "401" \
  "$BASE/plans"

# =============================================================================
section "6. SUBSCRIPTIONS — Start Trial  (POST /subscriptions/trial/{tenantId})"
# =============================================================================

#req "201 — Start trial" "201" \
#  -X POST "$BASE/subscriptions/trial/$TENANT_ID" -H "$AUTH"

req "409 — Duplicate trial" "409" \
  -X POST "$BASE/subscriptions/trial/$TENANT_ID" -H "$AUTH"

req "409 — Unknown tenant" "409" \
  -X POST "$BASE/subscriptions/trial/00000000-0000-0000-0000-000000000001" -H "$AUTH"

# =============================================================================
section "7. SUBSCRIPTIONS — Get Subscription  (GET /subscriptions/{tenantId})"
# =============================================================================

#req "200 — Get subscription" "200" \
#  "$BASE/subscriptions/$TENANT_ID" -H "$AUTH"

req "404 — Unknown tenant" "404" \
  "$BASE/subscriptions/00000000-0000-0000-0000-000000000002" -H "$AUTH"

# =============================================================================
section "8. SUBSCRIPTIONS — Change Plan  (PUT /subscriptions/{tenantId}/plan)"
# =============================================================================

req "200 — Upgrade FREE → PRO" "200" \
  -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"id\":\"$PRO_PLAN_ID\",\"planName\":\"PRO\"}"

req "200 — Upgrade PRO → ENTERPRISE" "200" \
  -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"id\":\"$ENTERPRISE_PLAN_ID\",\"planName\":\"ENTERPRISE\"}"

req "200 — Downgrade ENTERPRISE → FREE" "200" \
  -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"id\":\"$FREE_PLAN_ID\",\"planName\":\"FREE\"}"

req "404 — Unknown plan ID" "404" \
  -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"planName\":\"INVALID\"}"

req "422 — Missing planName field" "422" \
  -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{}"

# =============================================================================
section "9. USAGE — Record Usage  (POST /usage/{tenantId}?feature=X&quantity=Y)"
# UsageController uses @RequestParam — NOT request body
# Currently on FREE plan: API_CALL=1000, STORAGE_GB=5, ACTIVE_USERS=3, EXPORT=10
# =============================================================================

req "200 — Record API_CALL x1" "200" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=1" -H "$AUTH"

req "200 — Record API_CALL x100 (bulk)" "200" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=100" -H "$AUTH"

req "200 — Record STORAGE_GB x2" "200" \
  -X POST "$BASE/usage/$TENANT_ID?feature=STORAGE_MB&quantity=2" -H "$AUTH"

req "200 — Record EXPORT x1" "200" \
  -X POST "$BASE/usage/$TENANT_ID?feature=EXPORT&quantity=1" -H "$AUTH"

req "200 — Record ACTIVE_USERS x1" "200" \
  -X POST "$BASE/usage/$TENANT_ID?feature=ACTIVE_USERS&quantity=1" -H "$AUTH"

info "Counter state so far: API_CALL=101, STORAGE_GB=2, EXPORT=1, ACTIVE_USERS=1"

# Blow past the FREE plan API_CALL limit of 1000
# Current=101, sending 950 → total would be 1051 → exceeds 1000 → 429
req "429 — Exceed FREE API_CALL limit (101 used + 950 = 1051 > 1000)" "429" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=950" -H "$AUTH"

info "Verifying counter did NOT increment after the rejected 429 request..."
CURRENT_BODY=$(req "200 — Current usage after rejected request" "200" \
  "$BASE/usage/$TENANT_ID/current" -H "$AUTH")

API_CALL_USED=$(echo "$CURRENT_BODY" | python3 -c "
import sys, json
try:
    d = json.load(sys.stdin)
    # handle both list and map response shapes
    if isinstance(d, list):
        for item in d:
            if item.get('feature','').upper() == 'API_CALL':
                print(item.get('used', item.get('count', item.get('total','?'))))
                break
    elif isinstance(d, dict):
        usage = d.get('usage', d.get('counters', {}))
        if isinstance(usage, dict):
            print(usage.get('API_CALL', usage.get('api_call','?')))
except: pass
" 2>/dev/null)
info "API_CALL counter after rejected 950 = $API_CALL_USED (should be 101)"

req "400 — Invalid feature type" "400" \
  -X POST "$BASE/usage/$TENANT_ID?feature=INVALID_FEATURE&quantity=1" -H "$AUTH"

req "400 — Zero quantity" "400" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=0" -H "$AUTH"

req "400 — Negative quantity" "400" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=-1" -H "$AUTH"

req "401 — No token on usage" "401" \
  -X POST "$BASE/usage/$TENANT_ID?feature=API_CALL&quantity=1"

# =============================================================================
section "10. USAGE — Current Usage  (GET /usage/{tenantId}/current)"
# Reads live Redis counters — reflects real-time state
# =============================================================================

req "200 — Current month usage (live from Redis)" "200" \
  "$BASE/usage/$TENANT_ID/current" -H "$AUTH"

req "404 — Unknown tenant" "404" \
  "$BASE/usage/00000000-0000-0000-0000-000000000002/current" -H "$AUTH"

# =============================================================================
section "11. USAGE — History  (GET /usage/{tenantId}/history)"
# Reads from Postgres usage_records — populated by UsageAggregationScheduler
# Will be empty until scheduler fires at 01:00 AM.
# To test immediately: temporarily set cron to "0 * * * * *" (every minute)
# =============================================================================

req "200 — Usage history (from Postgres — may be empty until scheduler runs)" "200" \
  "$BASE/usage/$TENANT_ID/history" -H "$AUTH"

info "If history is empty [] — trigger the scheduler by temporarily setting"
info "UsageAggregationScheduler cron to '0 * * * * *' then revert after testing."

# =============================================================================
section "12. PAYMENTS — Add Payment Method  (POST /payments/{tenantId}/methods)"
# =============================================================================

#req "201 — Add Visa card" "201" \
#  -X POST "$BASE/payments/$TENANT_ID/methods" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"cardLastFour\":\"4242\",\"cardBrand\":\"VISA\",\"expiryMonth\":12,\"expiryYear\":2028}"

req "201 — Add Mastercard" "201" \
  -X POST "$BASE/payments/$TENANT_ID/methods" \
  -H "$AUTH" -H "Content-Type: application/json" \
  -d "{\"cardLastFour\":\"5555\",\"cardBrand\":\"MASTERCARD\",\"expiryMonth\":6,\"expiryYear\":2027}"

#req "422 — Invalid expiry month (13)" "422" \
#  -X POST "$BASE/payments/$TENANT_ID/methods" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"cardLastFour\":\"1234\",\"cardBrand\":\"VISA\",\"expiryMonth\":13,\"expiryYear\":2028}"
#
#req "422 — Card number too short (2 digits)" "422" \
#  -X POST "$BASE/payments/$TENANT_ID/methods" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"cardLastFour\":\"12\",\"cardBrand\":\"VISA\",\"expiryMonth\":12,\"expiryYear\":2028}"
#
#req "422 — Missing card brand" "422" \
#  -X POST "$BASE/payments/$TENANT_ID/methods" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"cardLastFour\":\"4242\",\"expiryMonth\":12,\"expiryYear\":2028}"

## =============================================================================
#section "13. PAYMENTS — Manual Charge  (POST /payments/{tenantId}/charge)"
## Upgrade to PRO first so invoice has a real non-zero amount ($29)
## MockPaymentProcessor has 80% success rate — charge may occasionally be FAILED
## =============================================================================
#
#info "Upgrading to PRO before charge (so invoice = \$29 base)..."
#curl -s -X PUT "$BASE/subscriptions/$TENANT_ID/plan" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"planId\":\"$PRO_PLAN_ID\"}" > /dev/null
#
#CHARGE_BODY=$(req "201 — Manual charge (MANUAL trigger)" "201" \
#  -X POST "$BASE/payments/$TENANT_ID/charge" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"trigger\":\"MANUAL\"}")
#
#INVOICE_ID=$(echo "$CHARGE_BODY" | python3 -c "
#import sys, json
#try:
#    d = json.load(sys.stdin)
#    for k in ['invoiceId','id','invoice_id']:
#        if k in d: print(d[k]); break
#except: pass
#" 2>/dev/null)
#info "Invoice ID = $INVOICE_ID"
#
#req "404 — Charge unknown tenant" "404" \
#  -X POST "$BASE/payments/00000000-0000-0000-0000-000000000000/charge" \
#  -H "$AUTH" -H "Content-Type: application/json" \
#  -d "{\"trigger\":\"MANUAL\"}"
#
## =============================================================================
#section "14. PAYMENTS — List Invoices  (GET /payments/{tenantId}/invoices)"
## =============================================================================
#
#INVOICES_BODY=$(req "200 — List invoices" "200" \
#  "$BASE/payments/$TENANT_ID/invoices" -H "$AUTH")
#
## Resolve INVOICE_ID from list if the charge didn't return it
#if [ -z "$INVOICE_ID" ]; then
#  INVOICE_ID=$(echo "$INVOICES_BODY" | python3 -c "
#import sys, json
#try:
#    d = json.load(sys.stdin)
#    items = d if isinstance(d, list) else d.get('content', d.get('invoices', []))
#    if items: print(items[0].get('id',''))
#except: pass
#" 2>/dev/null)
#  info "Resolved Invoice ID from list = $INVOICE_ID"
#fi
#
#req "404 — Invoices for unknown tenant" "404" \
#  "$BASE/payments/00000000-0000-0000-0000-000000000000/invoices" -H "$AUTH"
#
## =============================================================================
#section "15. PAYMENTS — List Transactions  (GET /payments/{tenantId}/transactions)"
## =============================================================================
#
#req "200 — List transactions" "200" \
#  "$BASE/payments/$TENANT_ID/transactions" -H "$AUTH"
#
#req "404 — Transactions for unknown tenant" "404" \
#  "$BASE/payments/00000000-0000-0000-0000-000000000000/transactions" -H "$AUTH"
#
## =============================================================================
#section "16. PAYMENTS — Refund Invoice  (POST /payments/invoices/{invoiceId}/refund)"
## =============================================================================
#
#if [ -n "$INVOICE_ID" ]; then
#  req "200 — Refund invoice" "200" \
#    -X POST "$BASE/payments/invoices/$INVOICE_ID/refund" -H "$AUTH"
#
#  req "409 — Double refund (already refunded)" "409" \
#    -X POST "$BASE/payments/invoices/$INVOICE_ID/refund" -H "$AUTH"
#else
#  info "⚠ Skipping refund — no INVOICE_ID (MockPaymentProcessor may have returned FAILED on charge)"
#fi
#
#req "404 — Refund non-existent invoice" "404" \
#  -X POST "$BASE/payments/invoices/999999/refund" -H "$AUTH"
#
## =============================================================================
#section "17. PAYMENTS — Recurring Billing  (POST /payments/{tenantId}/recurring)"
## RecurringBillingScheduler runs 1st of month at 02:00 AM
## This endpoint lets you trigger it manually for testing
## Idempotency: second call in same billing period must NOT double-charge
## =============================================================================
#
#req "200 — Trigger recurring billing" "200" \
#  -X POST "$BASE/payments/$TENANT_ID/recurring" -H "$AUTH"
#
#info "Second call same period — idempotency check (must not double-charge)"
#req "200 — Recurring billing idempotency" "200" \
#  -X POST "$BASE/payments/$TENANT_ID/recurring" -H "$AUTH"
#
## =============================================================================
#section "18. SUBSCRIPTIONS — Cancel  (DELETE /subscriptions/{tenantId})"
## =============================================================================
#
#req "200 — Cancel subscription" "200" \
#  -X DELETE "$BASE/subscriptions/$TENANT_ID" -H "$AUTH"
#
#req "404 — Cancel unknown tenant" "404" \
#  -X DELETE "$BASE/subscriptions/00000000-0000-0000-0000-000000000000" -H "$AUTH"
#
## =============================================================================
#section "19. KAFKA — Verify notification-service consumed events"
## No curl needed — check notification-service logs for these lines:
## =============================================================================
#
#echo ""
#info "Check notification-service logs for Kafka event consumption:"
#echo "  [NOTIFICATION] Usage recorded event received: {tenantId=$TENANT_ID, feature=API_CALL, ...}"
#echo "  [NOTIFICATION] invoice.created event received"
#echo "  [NOTIFICATION] payment.succeeded or payment.failed event received"
#echo ""
#info "Expected Kafka flow:"
#echo "  POST /usage  → Redis INCR → UsageEvent persisted → usage.recorded published"
#echo "  POST /charge → invoice.created → payment.succeeded/failed published"
#echo "  POST /refund → payment.refunded published"
#
## =============================================================================
#section "20. GATEWAY — Redis Rate Limiter"
## payments route: replenishRate=10, burstCapacity=20
## 30 rapid requests should exhaust the burst bucket and trigger 429s
## =============================================================================
#
#info "Firing 30 rapid requests to /payments/$TENANT_ID/invoices (burst=20, replenish=10/s)..."
#
#RATE_429=0; RATE_200=0; RATE_OTHER=0
#for i in $(seq 1 30); do
#  S=$(curl -s -o /dev/null -w "%{http_code}" \
#    "$BASE/payments/$TENANT_ID/invoices" -H "$AUTH")
#  case "$S" in
#    429) RATE_429=$((RATE_429+1)) ;;
#    200) RATE_200=$((RATE_200+1)) ;;
#    *)   RATE_OTHER=$((RATE_OTHER+1)) ;;
#  esac
#done
#
#echo ""
#echo "  200 OK:       $RATE_200"
#echo "  429 Throttled: $RATE_429"
#echo "  Other:        $RATE_OTHER"
#
#if [ "$RATE_429" -gt 0 ]; then
#  pass "Rate limiter working — $RATE_429 requests throttled"
#else
#  info "No 429s — replenishRate=10/s is fast enough to refill during curl loop."
#  info "To test clearly: set replenishRate: 1, burstCapacity: 3 in application.yml temporarily."
#fi

# =============================================================================
section "SUMMARY"
# =============================================================================

echo ""
echo -e "${BOLD}All requests routed via gateway (localhost:8080):${RESET}"
echo ""
echo "  Route              → Service          Port   Auth"
echo "  /auth/**           → tenant-service   8081   public"
echo "  /tenants/register  → tenant-service   8081   public"
echo "  /tenants/**        → tenant-service   8081   JWT"
echo "  /plans/**          → billing-service  8082   JWT"
echo "  /subscriptions/**  → billing-service  8082   JWT"
echo "  /usage/**          → billing-service  8082   JWT"
echo "  /payments/**       → payment-service  8083   JWT"
echo ""
echo -e "${BOLD}HTTP status codes exercised:${RESET}"
echo "  200/201  Happy path for every endpoint"
echo "  400      Empty body, invalid UUID, missing query param"
echo "  401      No JWT, malformed JWT, bad signature, spoofed header"
echo "  404      Unknown tenant / plan / subscription / invoice"
echo "  409      Duplicate slug, duplicate trial, double refund"
echo "  422      Blank fields, invalid enum, zero/negative quantity, bad card"
echo "  429      FREE plan usage limit exceeded, gateway Redis rate limiter"
echo ""
echo -e "${BOLD}Run context:${RESET}"
echo "  TENANT_ID : $TENANT_ID"
echo "  EMAIL     : $EMAIL"
echo "  SLUG      : $SLUG"
echo ""
echo -e "${GREEN}${BOLD}Done.${RESET}"
```