# AutoFueled Service

A **Spring Boot 4.2 / Java 25** REST API for tracking vehicle performance, fuel consumption, AI-scanned receipts, maintenance costs, tyre history, and routes. Integrates with PostgreSQL, MinIO/Silo S3, GraphHopper, Nominatim, Goriva.si, and Google Gemini.

## Key Features

- **Fuel Consumption Tracking**: Detailed monitoring of full and partial refuelings, costs, severity thresholds, and efficiency over time.
- **AI-Powered Fuel Receipt OCR**: Structured JSON extraction via **Google Gemini** (`POST /api/receipt/parse`) with Apache Tika MIME detection, city-level Nominatim geocoding, and temporary **MinIO/Silo S3** storage configured with a 7-day bucket lifecycle expiration rule.
- **Vehicle Statistics & Caching**: Aggregated statistics endpoint (`GET /api/vehicle/{vehicleId}/statistics?period=all|12m|YYYY`) backed by Spring Cache with targeted cache eviction on fuel, cost, and tyre mutations.
- **Vehicle Archiving**: Soft-archive support via `PATCH /api/vehicle/{id}/archived` to preserve retired vehicles in read-only mode.
- **Maintenance & Cost Management**: Categorized expenses with itemized service records and S3 file attachments.
- **Tyre Inventory & History**: Track tyre sets, seasonal swaps, and mileage driven per mounted set.
- **Mapping & Routing**: Integration with **GraphHopper** for city/rural/motorway route distance calculations and **Nominatim** for geocoding.
- **Regional Fuel Prices (Goriva.si)**: Live lookup of fuel station prices in Slovenia.
- **Automated Database Migrations**: 35 version-controlled schema migrations managed by **Flyway**.

## Technologies

- **Java 25**
- **Spring Boot 4.2.x** (WebMVC, Data JPA, Cache, Security)
- **PostgreSQL 18**
- **Flyway**
- **MinIO / Silo S3** (file attachments & temporary receipt storage)
- **Authelia** (stateless pre-authentication via `Remote-User` header; optional local dev bypass)
- **Google Gemini API** (receipt OCR)
- **GraphHopper** (routing & road-type breakdowns)
- **Nominatim & Goriva.si** (geocoding & regional fuel prices)
- **OkHttp, Gson & Apache Tika**
- **Docker**

---

## Getting Started

### Prerequisites

- **JDK 25** (e.g., Eclipse Temurin)
- **Maven 3.x** (or the included `./mvnw` wrapper)
- **Docker & Docker Compose**
- **PostgreSQL 18** (if running locally)
- **MinIO / Silo S3** (if running locally)

### Configuration

The application is configured via environment variables. Create a `.env` file or export the following variables:

| Variable | Description | Default (if applicable) |
| :--- | :--- | :--- |
| `POSTGRES_DB` | PostgreSQL database name | `postgres` |
| `POSTGRES_USER` | PostgreSQL username | `postgres` |
| `POSTGRES_PASSWORD` | PostgreSQL password | `postgres` |
| `GRAPH_HOPPER_KEY` | GraphHopper API key | |
| `MINIO_ROOT_USER` | MinIO / Silo access key | |
| `MINIO_ROOT_PASSWORD` | MinIO / Silo secret key | |
| `MINIO_BUCKET` | MinIO / Silo bucket name | |
| `GEMINI_API_KEY` | Google Gemini API key for receipt OCR (optional; returns `503` when unset) | `""` |
| `GEMINI_MODEL` | Gemini model name for receipt OCR | `gemini-3.5-flash-lite` |
| `APP_PUBLIC_URL` | Public app URL sent as `Referer` header to Nominatim | `https://localhost` |
| `SECURITY_SKIP_PREAUTH` | Set to `true` for local dev without Authelia pre-auth | `false` |

### Running Locally

1. **Build and run tests**:
   ```bash
   ./mvnw clean test package
   ```

2. **Run the application**:
   ```bash
   java -jar target/auto-fueled-service-*.jar
   ```

### Docker Support

Build and run using the provided Dockerfile:

```bash
docker build -t auto-fueled-service .
docker run -p 8080:8080 --env-file .env auto-fueled-service
```

---

## ⚙️ Development Setup

### 🪄 Updating Dependencies

Preview newer stable dependency versions:
```bash
./mvnw versions:display-property-updates
```

Update dependencies to the latest stable versions:
```bash
./mvnw versions:update-properties
```

---

## Deployment & Releases

### Automatic Releases (CalVer)

This project uses **Calendar Versioning (CalVer)** in the format `YYYY.M.MICRO`. Releases are automated via GitHub Actions.

#### How to release:

Merging a PR into `development` automatically rebases `development` into `master` via the **Rebase Development to Master** workflow.

When you are ready to cut a release:

1. Go to the **Actions** tab in GitHub.
2. Select the **CalVer Release and Docker Build** workflow.
3. Click **Run workflow** (optionally pass `custom_version` in `YYYY.M.MICRO` format to override the computed version).

This will:

- Calculate and bump `version` in `pom.xml` (CalVer) and sync `master` back to `development`.
- Build and push a production Docker image to **GitHub Container Registry (GHCR)**.
- Create a GitHub Release with notes (includes PR titles) after the Docker image succeeds.
- Prune old GHCR images.

---

### Pulling from GHCR

```bash
docker compose pull
docker compose up -d
```

If pulling from a private package, authenticate first with a GitHub PAT having the `read:packages` scope (`docker login ghcr.io`).

---

### Required GitHub Secrets

| Secret Name | Description | Required Scopes |
| :--- | :--- | :--- |
| `GHCR_PRUNE_TOKEN` | Used by the prune action to delete old images. | `read:packages`, `delete:packages` |

_Note: The default `GITHUB_TOKEN` does not have permissions to delete packages, which is why this manual secret is required for the pruning step._

---

## 📄 License

Copyright (c) 2023-2026 David Koprivec. **All Rights Reserved.**

Published solely for portfolio review, demonstration, and evaluation purposes. See [`LICENSE`](LICENSE) for details.
