# api-customer

The Exarep customer service. It is a REST API for creating, finding, updating and deleting customers. A customer is either an individual (CustomerIndividual) or a business (CustomerBusiness). Built with the Red Hat build of Quarkus on Java 25, backed by PostgreSQL, and secured with OIDC bearer tokens.

## Run it locally

You need Java 25 and Podman, with the Podman socket running so dev services can start containers:

```bash
systemctl --user enable --now podman.socket
./mvnw quarkus:dev
```

Dev mode starts PostgreSQL and Keycloak for you, loads the test customers, and serves the API on <http://localhost:8080>. Keycloak listens on port 8180 with the `exarep` realm from `src/main/resources/dev-realm.json`, so `portal-internal` can sign in against it.

| User  | Password | Roles                         |
| :---  | :---     | :---                          |
| alice | alice    | customer-read, customer-write |
| bob   | bob      | customer-read                 |
| carol | carol    | none                          |

These users and passwords only exist in the local dev realm.

- OpenAPI document: <http://localhost:8080/q/openapi>
- Swagger UI: <http://localhost:8080/q/swagger-ui>
- Health: <http://localhost:8080/q/health>

## Test

```bash
./mvnw test
```

The tests run against real PostgreSQL and Keycloak dev services, so Podman must be running.

## Build container images

The Containerfiles use Red Hat Hardened Images and run as UID 65532.

JVM image:

```bash
./mvnw package
podman build -t api-customer:latest .
podman run --rm -p 8080:8080 --env-file api-customer.env api-customer:latest
```

Native image (add `-Dquarkus.native.container-build=true` if GraalVM is not installed):

```bash
./mvnw package -Dnative
podman build -f Containerfile.native -t api-customer:native .
podman run --rm -p 8080:8080 --env-file api-customer.env api-customer:native
```

## Configuration

In production the service reads its connection details from environment variables. Don't commit an env file.

| Variable               | Description                                                      |
| :---                   | :---                                                             |
| `DB_URL`               | JDBC URL, for example `jdbc:postgresql://db:5432/customer`       |
| `DB_USERNAME`          | Database user                                                    |
| `DB_PASSWORD`          | Database password                                                |
| `OIDC_AUTH_SERVER_URL` | OIDC issuer, for example `https://auth.exarep.com/realms/exarep` |
| `OIDC_CLIENT_ID`       | OIDC client ID for this service                                  |

Flyway applies the schema at startup.

## API

All endpoints live under `/api/v1/customers`. Callers need a bearer token that carries the `customer-read` role to read, and the `customer-write` role to change data.

| Method   | Path                             | Role           | Description                             |
| :---     | :---                             | :---           | :---                                    |
| `GET`    | `/api/v1/customers`              | customer-read  | List customers, ordered by display name |
| `GET`    | `/api/v1/customers/{customerId}` | customer-read  | Get one customer                        |
| `POST`   | `/api/v1/customers`              | customer-write | Create an individual or business        |
| `PUT`    | `/api/v1/customers/{customerId}` | customer-write | Replace a customer's details            |
| `DELETE` | `/api/v1/customers/{customerId}` | customer-write | Delete a customer                       |

The list endpoint takes `type` (`INDIVIDUAL` or `BUSINESS`), `search` (a case-insensitive match on display name), `page` (zero-based) and `size` (1 to 100, default 20).

Request and response bodies use `customerType` to choose the shape:

```json
{"customerType": "INDIVIDUAL", "firstName": "Pat", "lastName": "Lee", "dateOfBirth": "1990-02-03"}
```

```json
{"customerType": "BUSINESS", "legalName": "Bluebonnet Farms LLC", "dbaName": "Bluebonnet Farms", "taxId": "75-7654321"}
```

Responses add `customerId`, `displayName`, `createdAt` and `updatedAt`. A customer's type can't change after it is created: a `PUT` that tries to change it returns 409.

## Data model

The `customer` table holds the fields every customer shares. `customer_individual` and `customer_business` share its primary key and hold the fields for each type. The schema is in `src/main/resources/db/migration`.

Each type draws IDs from its own sequence, so the first digit of a customer ID shows the type:

| Type       | Sequence                              | First ID   |
| :---       | :---                                  | ---:       |
| Business   | `customer_business_customer_id_seq`   | 1000000000 |
| Individual | `customer_individual_customer_id_seq` | 2000000000 |

Test data in `src/main/resources/db/testdata` uses IDs 1 to 6, below both sequences, and loads only in dev and test.

## Maven repositories

`pom.xml` declares the Red Hat GA repository (<https://maven.repository.redhat.com/ga>), because the Red Hat build of Quarkus isn't on Maven Central. A mirror in your `settings.xml`, such as the Exarep Nexus, takes precedence over it.
