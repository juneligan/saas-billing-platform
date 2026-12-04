#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="${TMPDIR:-/tmp}/saas-billing-platform"
POSTGRES_DB="saas_billing"
STARTED_BREW_SERVICES=()
APP_NAMES=()
APP_PIDS=()
TAIL_PID=""
POSTGRES_APP_STARTED=0

export DB_USERNAME="${DB_USERNAME:-$(id -un)}"
export DB_PASSWORD="${DB_PASSWORD-}"
export JWT_SECRET="${JWT_SECRET:-MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=}"

fail() {
  printf 'Error: %s\n' "$*" >&2
  exit 1
}

port_ready() {
  nc -z 127.0.0.1 "$1" >/dev/null 2>&1
}

wait_for_port() {
  local service="$1"
  local port="$2"
  local attempts=60

  printf 'Waiting for %s on port %s' "$service" "$port"
  while (( attempts > 0 )); do
    if port_ready "$port"; then
      printf ' ready\n'
      return 0
    fi
    printf '.'
    sleep 2
    attempts=$((attempts - 1))
  done
  printf '\n'
  fail "$service did not become ready on port $port"
}

start_brew_service() {
  local formula="$1"
  local port="$2"

  if port_ready "$port"; then
    printf '%s is already listening on port %s\n' "$formula" "$port"
    return
  fi

  brew list --versions "$formula" >/dev/null 2>&1 \
    || fail "Homebrew formula '$formula' is not installed. Install it with: brew install $formula"

  printf 'Starting Homebrew service %s\n' "$formula"
  brew services start "$formula"
  STARTED_BREW_SERVICES+=("$formula")
  wait_for_port "$formula" "$port"
}

pg_is_ready() {
  if command -v pg_isready >/dev/null 2>&1; then
    pg_isready -h 127.0.0.1 -p 5432 >/dev/null 2>&1
  elif [[ -x /Applications/Postgres.app/Contents/Versions/latest/bin/pg_isready ]]; then
    /Applications/Postgres.app/Contents/Versions/latest/bin/pg_isready \
      -h 127.0.0.1 -p 5432 >/dev/null 2>&1
  else
    return 1
  fi
}

start_postgres() {
  local formula=""
  local candidate

  if pg_is_ready; then
    printf 'PostgreSQL is already ready on port 5432\n'
    return
  fi

  for candidate in postgresql@18 postgresql@17 postgresql@16 postgresql@15 postgresql; do
    if brew list --versions "$candidate" >/dev/null 2>&1; then
      formula="$candidate"
      break
    fi
  done

  if [[ -n "$formula" ]]; then
    start_brew_service "$formula" 5432
  elif [[ -d /Applications/Postgres.app ]]; then
    printf 'Starting Postgres.app\n'
    PATH="/Applications/Postgres.app/Contents/Versions/latest/bin:$PATH"
    export PATH
    open -a /Applications/Postgres.app
    POSTGRES_APP_STARTED=1
    wait_for_port "Postgres.app" 5432
  else
    fail "PostgreSQL is not running and no supported local installation was found. Install postgresql with Homebrew or install/start Postgres.app."
  fi
}

psql_local() {
  PGPASSWORD="$DB_PASSWORD" psql \
    -h 127.0.0.1 -p 5432 -U "$DB_USERNAME" "$@"
}

ensure_database() {
  local exists

  command -v psql >/dev/null 2>&1 \
    || fail "psql was not found. Add PostgreSQL's bin directory to PATH."

  if ! exists="$(psql_local -d postgres -tAc \
    "SELECT 1 FROM pg_database WHERE datname = '${POSTGRES_DB}'")"; then
    fail "Could not connect to PostgreSQL as '$DB_USERNAME'. Set DB_USERNAME and DB_PASSWORD to a local PostgreSQL role."
  fi

  if [[ "$exists" != "1" ]]; then
    printf 'Creating PostgreSQL database %s\n' "$POSTGRES_DB"
    PGPASSWORD="$DB_PASSWORD" createdb \
      -h 127.0.0.1 -p 5432 -U "$DB_USERNAME" "$POSTGRES_DB"
  else
    printf 'PostgreSQL database %s already exists\n' "$POSTGRES_DB"
  fi
}

start_app() {
  local name="$1"
  local module="$2"

  APP_NAMES+=("$name")
  (
    cd "$ROOT_DIR"
    exec ./gradlew ":${module}:bootRun"
  ) >"$LOG_DIR/$name.log" 2>&1 &
  APP_PIDS+=("$!")
}

cleanup() {
  local index

  trap - EXIT INT TERM
  printf '\nStopping application services...\n'

  if [[ -n "$TAIL_PID" ]]; then
    kill "$TAIL_PID" 2>/dev/null || true
    wait "$TAIL_PID" 2>/dev/null || true
  fi

  for index in "${!APP_PIDS[@]}"; do
    kill "${APP_PIDS[$index]}" 2>/dev/null || true
  done
  for index in "${!APP_PIDS[@]}"; do
    wait "${APP_PIDS[$index]}" 2>/dev/null || true
  done

  for index in "${!STARTED_BREW_SERVICES[@]}"; do
    brew services stop "${STARTED_BREW_SERVICES[$index]}" || true
  done

  if (( POSTGRES_APP_STARTED )); then
    printf 'Postgres.app was started for this run and is left open.\n'
  fi
}

command -v brew >/dev/null 2>&1 || fail "Homebrew is required to start Kafka and Redis."
command -v nc >/dev/null 2>&1 || fail "nc is required to check local service ports."
[[ -x "$ROOT_DIR/gradlew" ]] || fail "Gradle wrapper not found at $ROOT_DIR/gradlew"

mkdir -p "$LOG_DIR"
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

start_postgres
ensure_database
start_brew_service redis 6379
start_brew_service kafka 9092

printf '\nStarting application services (logs: %s)\n' "$LOG_DIR"
start_app tenant-service tenant-service
start_app billing-service billing-service
start_app payment-service payment-service
start_app notification-service notification-service
start_app api-gateway api-gateway

tail -n 0 -F "$LOG_DIR"/*.log &
TAIL_PID="$!"

for index in "${!APP_NAMES[@]}"; do
  name="${APP_NAMES[$index]}"
  port=8081
  case "$name" in
    billing-service) port=8082 ;;
    payment-service) port=8083 ;;
    notification-service) port=8084 ;;
    api-gateway) port=8080 ;;
  esac

  attempts=90
  printf 'Waiting for %s on port %s' "$name" "$port"
  while (( attempts > 0 )) && ! port_ready "$port"; do
    if ! kill -0 "${APP_PIDS[$index]}" 2>/dev/null; then
      printf '\n%s exited during startup. Check %s/%s.log\n' "$name" "$LOG_DIR" "$name" >&2
      exit 1
    fi
    printf '.'
    sleep 2
    attempts=$((attempts - 1))
  done
  if ! port_ready "$port"; then
    printf '\n'
    fail "$name did not become ready on port $port"
  fi
  printf ' ready\n'
done

printf '\nAll services are running. API gateway: http://localhost:8080\n'
printf 'Press Ctrl+C to stop the apps and any Homebrew services started by this script.\n'
printf 'Logs are in %s\n' "$LOG_DIR"

while true; do
  for index in "${!APP_PIDS[@]}"; do
    if ! kill -0 "${APP_PIDS[$index]}" 2>/dev/null; then
      wait "${APP_PIDS[$index]}" || true
      printf '\n%s stopped unexpectedly. Check %s/%s.log\n' \
        "${APP_NAMES[$index]}" "$LOG_DIR" "${APP_NAMES[$index]}" >&2
      exit 1
    fi
  done
  sleep 2
done
