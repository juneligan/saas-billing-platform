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
| `--fields FIELD,...` | No | `name:String` | Comma-separated `name:type` fields. Supports scalar types (`String`, `Integer`, `Long`, `Boolean`, `BigDecimal`, `LocalDate`, `LocalDateTime`, and `UUID`), `List<T>`, or an existing Java type. Append `?` to make a field optional, for example `description:String?`. |
| `--relationships RELATIONSHIP,...` | No | Off | Add JPA associations for matching `--fields` entries. Supports `field:ManyToOne:Target`, `field:OneToOne:Target?`, and `field:OneToMany:Target`; the previous angle-bracket form remains supported. |
| `--relationship-fields VALUE` | No | Ignored | Reserved for future use; related fields are currently ignored. |
| `--no-dups [FIELD,...]` | No | Off; bare flag uses `id` | Require each listed field to be unique independently. For example, `--no-dups username,email` prevents repeated usernames and repeated emails. The generated primary key is already unique, so use resource fields for additional checks. |
| `--no-com-dups FIELD,...` | No | Off | Require the listed fields to be unique as a combination. For example, `--no-com-dups country,code` permits repeated countries or codes individually, but not a repeated country+code pair. |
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

Example with independent and composite uniqueness rules:

```bash
python3 scripts/generate-crud.py \
  --module sb-ecom \
  --package com.ecommerce.projectone \
  --resource User \
  --fields 'username:String,email:String,country:String,code:String' \
  --no-dups username,email \
  --no-com-dups country,code \
  --db
```

Duplicate checks run on create and update. A duplicate raises a
resource-specific exception, such as `UserDuplicateResourceException`, with a
resource-specific error code such as `USER_DUPLICATE_RESOURCE`. The generated
`GlobalExceptionHandler` handles it as a `BusinessException` and returns HTTP
409. Generated entities and Flyway migrations include the matching unique
constraints as a second line of protection.

## Relationships

`--relationships` adds JPA associations to fields of the same name in
`--fields`. The field type must match the relationship target (or
`List<Target>` for `OneToMany`). The target class does not need to exist when
generating; the generator assumes it will be available under the configured
package's `domain` package. Generated Java references that target, so the
project will not compile until the target class is created. If its repository
is absent, the generated service assigns an ID-only target reference instead
of checking that the target row exists. When no target class is found, the
printed FK SQL assumes the target ID uses the resource's `--id-type`. For
example, a `ClickEvent` with a required `UrlMapping` parent:

```bash
--resource ClickEvent \
--fields 'clickTimestamp:LocalDateTime,urlMapping:UrlMapping' \
--relationships 'urlMapping:ManyToOne:UrlMapping' \
--db
```

The entity gets `@ManyToOne(fetch = FetchType.LAZY)` and a non-null
`url_mapping_id` join column. Request and response DTOs expose `urlMappingId`,
not the JPA entity. If a target repository exists, the generated service
resolves the ID through it; otherwise it creates a target reference using that
ID without checking target existence. Add `?` after the relationship type to
make the join optional. With `--db`, the migration adds the relationship
column, but not its foreign-key constraint. The generator prints optional SQL
to add the FK after the target table exists.

For an owning one-to-one relationship, use
`--fields 'profile:Profile' --relationships 'profile:OneToOne:Profile'`. The generated join column is
unique, so one target row can be referenced by at most one resource row. It is
lazy and does not cascade by default; this avoids implicitly creating or
deleting a separately managed target. Add `?` to make the join nullable.

For a collection, use
`--fields 'clickEvents:List<ClickEvent>' --relationships 'clickEvents:OneToMany:ClickEvent'`.
It gets `CascadeType.ALL` and `orphanRemoval = true`; the generated response
exposes child IDs, while the parent request does not create or replace child
objects. The unidirectional collection uses `@JoinColumn` and the generator
prints optional SQL for the target table's FK column and constraint. To map an
existing bidirectional relationship, the angle-bracket form can include
`:mappedBy`, for example
`clickEvents:OneToMany<ClickEvent>:urlMapping`; the target must then expose the
matching `@ManyToOne` field. The generated parent migration does not add a
child-side column.

The collection is written under
`sb-ecom/postman/catalog/categories/Category.postman_collection.json`.
Collections are grouped by domain and resource; `--domain` defaults to the
module name. The collection includes GET list/by-ID, POST, PUT, and DELETE
requests, editable JSON bodies, saved expected `ApiResponse` success and
not-found examples, and a duplicate example when uniqueness options are used,
plus `baseUrl`/`resourceId` variables. Import the JSON into Postman and set the
variables for your running service. Every request sends `X-Request-Id`; a
collection pre-request script generates a fresh UUID and the API echoes it as
`meta.requestId`.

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

`--fields` accepts comma-separated `name:type` entries. Scalar types are
`String`, `Integer`, `Long`, `Boolean`, `BigDecimal`, `LocalDate`,
`LocalDateTime`, and `UUID`. Fields are required by default; append `?` to make
one optional. The generator targets modules with Spring Web (or WebMVC), Spring
Data JPA, and Spring Validation.

Existing Java classes and `List<T>` fields are supported, for example:

```bash
--fields 'urlMapping:UrlMapping,clickTimestamp:LocalDateTime,tags:List<String>,mappings:List<UrlMapping>'
```

Simple custom type names must resolve to exactly one `.java` source file under
the target module's `src/main/java`; otherwise, pass a fully qualified class
name. List types support one scalar or custom element type (no nested lists).
The type is included in the generated entity and request/response DTOs, but the
generator does not infer a JPA mapping for custom objects or lists. Configure
the entity mapping and any converters manually. Use `--relationships` for
persisted associations between JPA entities. Duplicate-field options support
scalar fields only.

When `--db` is used with custom object or list fields, the generated migration
contains only scalar columns. The terminal prints PostgreSQL SQL examples
without writing them to a file: a JSONB column for an object/list, and both a
JSONB column and child-table option for lists. Adapt the preview to the desired
schema and place it in a new Flyway migration as needed. For a new table, add
the chosen column/table definitions to the generated migration before applying
it; for an already-created table, use a new versioned migration with `ALTER
TABLE` or `CREATE TABLE`.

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
