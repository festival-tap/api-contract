# festival-tap/api-contract

Design-first **OpenAPI 3.0** REST specification and zero-dependency **Java 24 JPMS** data-transfer records (`com.festivaltap.contract`) for the **festival-tap** platform[cite: 8].

This repository defines the **shared HTTP wire protocol** between the web client (`ui`) and HTTP/API Gateway ingress adapters (`ingress`)[cite: 8]. Request and response payloads are not hand-written—all wire DTOs are generated directly from `openapi.yaml` during build and published as immutable, versioned artifacts[cite: 8].

---

## Table of Contents

<details open>
<summary><strong>Contents</strong></summary>

* [Contract Principles](#contract-principles)
* [Repository Structure](#repository-structure)
* [Generated Wire DTOs & JPMS Module](#generated-wire-dtos--jpms-module)
* [API Endpoints](#api-endpoints)
* [Consuming the Package](#consuming-the-package)
* [Local Build & Validation](#local-build--validation)
* [Packaging & Release Governance](#packaging--release-governance)
</details>

---

## Contract Principles

* **Design-First Schema Ownership:** Every REST endpoint, HTTP status code, parameter, and JSON payload is authored in `src/main/resources/openapi.yaml` before backend or frontend implementation begins.
* **Zero Hand-Written Wire DTOs:** Pure Java 24 `record` types are generated automatically from `openapi.yaml` during the Maven build (`generate-sources`), eliminating serialization drift.
* **Zero Framework & Reflection Bloat:** Custom Mustache templates (`src/main/openapi-templates/model.mustache`) emit plain JDK `record` classes without Jackson, Gson, Jakarta, Spring, or validation annotations, while `maven-enforcer-plugin` enforces Java 24+, release versioning, and banned framework dependencies.
* **Strict JPMS Encapsulation:** Packaged as a named Java module (`com.festivaltap.contract`) exporting `com.festivaltap.contract.dto`.
* **Complementary to Consumer-Driven Contracts (`Pact`):** `api-contract` defines the **structural wire schema**, while consumer/provider tests in `ui` and `ingress` verify **behavioral interactions**[cite: 8].

---

## Repository Structure

```text
api-contract/
├── .github/
│   └── workflows/
│       ├── ci.yml                     # Spec & boundary checks + Java 24 JPMS DTO verification
│       └── publish.yml                # Publishes versioned JAR to GitHub Packages & attaches openapi.yaml on tag
├── src/
│   └── main/
│       ├── java/
│       │   └── module-info.java       # JPMS descriptor exporting com.festivaltap.contract.dto
│       ├── openapi-templates/
│       │   └── model.mustache         # Custom template generating pure Java 24 records
│       └── resources/
│           └── openapi.yaml           # Canonical OpenAPI 3.0.3 specification
├── .gitignore
├── LICENSE
├── pom.xml                            # Maven build (Enforcer + OpenAPI Generator + Java 24 JPMS)
└── README.md
```

[cite: 8]

---

## Generated Wire DTOs & JPMS Module

* **Maven Coordinates:** `com.festivaltap:api-contract`
* **JPMS Module Name:** `com.festivaltap.contract`
* **Exported Package:** `com.festivaltap.contract.dto`
* **Bundled Resource:** `/openapi.yaml` (at JAR root)[cite: 8]

| Generated Record | OpenAPI Schema | Record Components |
| :--- | :--- | :--- |
| **`ApiCreateDispenserRequest`** | `ApiCreateDispenserRequest` | `Double flowVolume` |
| **`ApiDispenser`** | `ApiDispenser` | `String id`, `Double flowVolume`, `String status`, `OffsetDateTime createdAt`, `OffsetDateTime updatedAt`, `Double totalSpent` |
| **`ApiStatusChangeRequest`** | `ApiStatusChangeRequest` | `String status`, `OffsetDateTime updatedAt` |
| **`ApiSpendingResponse`** | `ApiSpendingResponse` | `Double amount`, `List<ApiUsageLine> usages` |
| **`ApiUsageLine`** | `ApiUsageLine` | `OffsetDateTime openedAt`, `OffsetDateTime closedAt`, `Double flowVolume`, `Double totalSpent` |
| **`ApiErrorResponse`** | `ApiErrorResponse` | `String error`, `String message`, `Integer statusCode`, `OffsetDateTime timestamp`[cite: 8] |

---

## API Endpoints

Base server URL: `http://localhost:8080/api/v1`[cite: 8]

| Method | Path | Operation ID | Responses | Summary |
| :--- | :--- | :--- | :--- | :--- |
| **`POST`** | `/dispenser` | `createTap` | `201` (`ApiDispenser`), `400` (`ApiErrorResponse`) | Create a new beer dispenser (`flow_volume`). |
| **`GET`** | `/dispenser` | `listTaps` | `200` (`ApiDispenser[]`) | List all dispensers. |
| **`PUT`** | `/dispenser/{id}/status` | `changeTapStatus` | `204`, `400`, `404`, `409` (`ApiErrorResponse`) | Open or close a dispenser (`status`, `updated_at`). |
| **`GET`** | `/dispenser/{id}/spending` | `getTapSpending` | `200` (`ApiSpendingResponse`), `404` (`ApiErrorResponse`) | Retrieve total billing amount and per-pour usage lines[cite: 8]. |

*(Exact parameter constraints, formats, and required properties are governed by `src/main/resources/openapi.yaml`.)*[cite: 8]

---

## Consuming the Package

### Maven Dependency

Add `com.festivaltap:api-contract` to your consumer `pom.xml` (such as `festival-tap/ingress`):

```xml
<dependency>
    <groupId>com.festivaltap</groupId>
    <artifactId>api-contract</artifactId>
    <version>1.0.0</version>
</dependency>
```

### JPMS Module Requirement

In a downstream JPMS module (`module-info.java`), declare:

```java
requires com.festivaltap.contract;
```

### Downstream Consumers

* **`festival-tap/ingress`:** Requires `com.festivaltap.contract` to parse incoming HTTP/API Gateway JSON payloads into `com.festivaltap.contract.dto` records and translate them to/from `festival-tap/ports` types without coupling to `core` internals[cite: 8].
* **`festival-tap/ui`:** Consumes the `openapi.yaml` release asset to generate TypeScript API models and client code[cite: 8].
* **`festival-tap/user-stories`:** Validates endpoints black-box over HTTP against the documented request and response payloads[cite: 8].

---

## Local Build & Validation

Enforce dependency boundaries, generate the Java 24 `record` DTOs, and verify JPMS compilation locally[cite: 5, 8]:

```bash
mvn -B clean verify
```

To install `com.festivaltap:api-contract` into your local Maven repository (`~/.m2`) for local development in `festival-tap/ingress`[cite: 8]:

```bash
mvn -B clean install
```

Generated Java sources are written to `target/generated-sources/openapi/src/gen/java/main/com/festivaltap/contract/dto`[cite: 5, 8].

---

## Packaging & Release Governance

* **Semantic Versioning (`SemVer`):** Breaking schema or endpoint changes increment `MAJOR`; backward-compatible additions increment `MINOR`; documentation or description refinements increment `PATCH`.
* **Release-Only Versioning:** `maven-enforcer-plugin` blocks `-SNAPSHOT` versions; `pom.xml` carries a release version (such as `1.0.0`) updated from the Git tag during release publication.
* **Immutable Package Publishing:** Pushing a SemVer tag (`v1.0.0`) runs `.github/workflows/publish.yml` to deploy `com.festivaltap:api-contract:<version>` to **GitHub Packages** (`https://maven.pkg.github.com/festival-tap/api-contract`) and attach `openapi.yaml` to the GitHub Release[cite: 5, 8].