# CRUD scaffold generator

Run from the repository root. The generator creates a JPA entity, repository,
service interface and implementation, REST controller, request and response
DTOs, service/controller unit tests, an importable Postman collection, a
resource-specific not-found exception, and shared API response/exception
support classes when they do not already exist.

```bash
python3 scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --domain catalog \
  --resource Category \
  --base-url http://localhost:8085 \
  --fields 'name:String,description:String?'
```

## Available arguments

| Argument | Required | Default | Purpose and usage |
|---|---:|---|---|
| `--module MODULE` | Yes | — | Target Java Gradle module, such as `sb-ecom` or `billing-service`. |
| `--package PACKAGE` | Yes | — | Java base package for generated classes, such as `com.ecommerce.projectone`. |
| `--resource NAME` | Yes | — | Singular PascalCase resource name, such as `Category`; used to name classes and derive the endpoint path. |
| `--domain NAME` | No | Module name | Domain folder for the generated Postman collection, such as `catalog`. |
| `--base-url URL` | No | `http://localhost:8080` | Default `baseUrl` variable in the Postman collection. |
| `--id-type TYPE` | No | `UUID` | Generated primary-key type. Supported values: `UUID`, `Long`, and `Integer`. |
| `--fields FIELD,...` | No | `name:String` | Comma-separated `name:type` fields. Supported types: `String`, `Integer`, `Long`, `Boolean`, `BigDecimal`, `LocalDate`, `LocalDateTime`, and `UUID`. Append `?` to a field type to make it optional, for example `description:String?`. |
| `--db` | No | Off | Generate a new versioned Flyway `CREATE TABLE` migration for the resource. |
| `--migration-version NUMBER` | No | Next available version | Set the Flyway version explicitly. Requires `--db` or `--idempotent`; an existing version is never overwritten. |
| `--idempotent` | No | Off | Make POST/create idempotent using the `Idempotency-Key` header and persistent replay storage. Generates its own Flyway migration. |
| `--force` | No | Off | Overwrite colliding generated source and test files after listing them. Does not overwrite Flyway migrations or existing shared support classes. |

Example with optional fields, a Long ID, and database migration generation:

```bash
python3 scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --domain catalog \
  --resource Category \
  --id-type Long \
  --db \
  --migration-version 3 \
  --fields 'name:String,description:String?'
```

The collection is written under
`sb-ecom/postman/catalog/categories/Category.postman_collection.json`.
Collections are grouped by domain and resource; `--domain` defaults to the
module name. The collection includes GET list/by-ID, POST, PUT, and DELETE
requests, editable JSON bodies, saved expected `ApiResponse` success and
not-found examples, and `baseUrl`/`resourceId` variables. Import the JSON into
Postman and set the variables for your running service. Every request sends
`X-Request-Id`; a collection pre-request script generates a fresh UUID and the
API echoes it as `meta.requestId`.

`traceId` is not a request header and Postman does not create it. The generated
controller reads it from `MDC.get("traceId")`, where tracing instrumentation
(for example Micrometer Tracing/OpenTelemetry) can populate it. Without tracing
configured, it is `null`; add tracing to the application if you need distributed
trace correlation.

Generated CRUD endpoints return the common `ApiResponse` envelope. The
generator adds `BusinessException`, `GlobalExceptionHandler`, and response
types (`ApiResponse`, `ApiError`, `FieldErrorDetail`, `PaginationMeta`, and
`Meta`) only when those files are missing. Each resource gets its own
`<Resource>NotFoundException`, returning a 404 with a resource-specific error
code. Delete returns HTTP 200 with a success envelope so it follows the same
response contract.

Database migration generation is opt-in. Add `--db` to create a Flyway
`CREATE TABLE` migration using the next available version. To choose a version
explicitly, pass `--migration-version` with `--db`:

```bash
python3 scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --domain catalog \
  --resource Category \
  --db \
  --migration-version 3 \
  --fields 'name:String,description:String?'
```

```bash
python3 scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --resource Category \
  --id-type Long \
  --domain catalog \
  --base-url http://localhost:8085 \
  --db \
  --force \
  --fields 'categoryName:String,categoryDescription:String?'
```

The script refuses to use a Flyway version that already exists. It never edits
or overwrites existing migrations; use a new versioned migration for subsequent
schema changes.

IDs default to UUID. Select `Long` or `Integer` for database-generated identity
columns with `--id-type Long` or `--id-type Integer`.

For the main billing service, use `--module billing-service` and
`--package com.saas.billing.billing`. The `sb-ecom` module is configured for
PostgreSQL; start a local PostgreSQL instance and create the `sb_ecom` database
before running it. Override the defaults with `DB_URL`, `DB_USERNAME`, and
`DB_PASSWORD` when needed.

`--fields` accepts comma-separated `name:type` entries. Supported types are
`String`, `Integer`, `Long`, `Boolean`, `BigDecimal`, `LocalDate`,
`LocalDateTime`, and `UUID`. Fields are required by default; append `?` to make
one optional. The generator targets modules with Spring Web (or WebMVC), Spring
Data JPA, and Spring Validation.

If generated files already exist, `--force` overwrites the matching source and
test files and prints the paths first. `--force` never overwrites migrations.

The generated endpoint is `/api/v1/categories` with GET (list and by ID), POST,
PUT (by ID), and DELETE (by ID). Review the generated migration and customize
validation, authorization, and resource-specific rules before using the
generated scaffold; a migration is created only when `--db` is specified.

## Idempotent create

Add `--idempotent` to make only the POST/create endpoint idempotent. It requires
Flyway and generates persistent idempotency storage plus its own versioned
migration.
The first request stores the request hash, HTTP status, Location, and exact
`ApiResponse` JSON in the same transaction as the resource creation. Repeating
the same key and body replays that response, including its original request
metadata. Reusing the key with a different body returns HTTP 409; a missing or
oversized key returns HTTP 400. Keys are scoped by domain and resource and are
retained until you remove them from the idempotency table.

```bash
./scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --domain catalog \
  --resource Category \
  --id-type Long \
  --idempotent \
  --fields 'name:String,description:String?'
```

The generated Postman create request includes an `Idempotency-Key` header and a
sample `idempotencyKey` variable. Reuse its value to retry/replay that request;
change it before creating another resource. When combined with `--db`, the
resource migration uses the selected or next version and the idempotency table
migration gets the next available version. Without `--db`, only the
idempotency-table migration is generated.
