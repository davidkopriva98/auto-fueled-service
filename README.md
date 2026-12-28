# AutoFueled Service

A comprehensive Spring Boot backend for tracking vehicle performance, fuel consumption, maintenance costs, and tyre history. This service integrates with external maps and regional fuel data to provide a complete vehicle management ecosystem.

## Key Features

- **Fuel Consumption Tracking**: Detailed monitoring of fuel usage, costs, and efficiency over time.
- **Maintenance & Cost Management**: Manage vehicle-related expenses with categorized cost types and service items.
- **Tyre Inventory & History**: Track tyre changes, usage patterns, and inventory status.
- **Mapping & Routing**: Integration with GraphHopper for route distance and speed-based calculations.
- **Regional Fuel Prices (Goriva)**: Real-time lookup of fuel station prices (focused on Slovenia).
- **Object Storage**: Secure image and document storage for vehicles and maintenance records via Minio.
- **Automated Database Migrations**: Version-controlled schema updates using Flyway.

## Technologies

- **Java 21**: Leveraging the latest language features and performance.
- **Spring Boot 3.5.x**: Core framework for web, security, and data management.
- **PostgreSQL**: Robust relational database for vehicle and transaction data.
- **Flyway**: Database schema migration and versioning.
- **Minio**: S3-compatible object storage for file attachments.
- **Auth0**: Secure OAuth2/JWT-based authentication.
- **GraphHopper**: API for advanced mapping and routing services.
- **Docker**: Containerized deployment for consistent environments.

---

## Getting Started

### Prerequisites

- **JDK 21** (e.g., Eclipse Temurin or Amazon Corretto)
- **Maven 3.x**
- **Docker & Docker Compose**
- **PostgreSQL** (if running locally)
- **Minio** (if running locally)

### Configuration

The application is configured via environment variables. Create a `.env` file or export the following variables:

| Variable | Description | Default (if applicable) |
| :--- | :--- | :--- |
| `POSTGRES_DB` | PostgreSQL database name | `postgres` |
| `POSTGRES_USER` | PostgreSQL username | `postgres` |
| `POSTGRES_PASSWORD` | PostgreSQL password | `postgres` |
| `GRAPH_HOPPER_KEY` | GraphHopper API Key | |
| `MINIO_ROOT_USER` | Minio Access Key | |
| `MINIO_ROOT_PASSWORD` | Minio Secret Key | |
| `MINIO_BUCKET` | Minio Bucket Name | |

### Running Locally

1. **Build the project**:
   ```bash
   ./mvnw clean package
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

### 🪄 Updating deps

Check for deps updates and preview the newest stable versions:
```mvn versions:display-property-updates```

Update deps to latest, stable versions:
```mvn versions:update-properties```

---

## Deployment & Releases

### Automatic Releases (CalVer)
This project uses **Calendar Versioning (CalVer)** in the format `YYYY.M.MICRO`. Releases are automated via GitHub Actions.

#### How to release:
Merging a PR into `development` automatically rebases `development` into `master` via the **Rebase Development to Master** workflow.

When you are ready to cut a release:
1. Go to the **Actions** tab in GitHub.
2. Select the **CalVer Release and Docker Build** workflow.
3. Click **Run workflow**.

This will:
- Calculate and bump `version` in `pom.xml` (CalVer) and sync `master` back to `development`.
- Build and push a production Docker image to **GitHub Container Registry (GHCR)**.
- Create a GitHub Release with notes (includes PR titles) after the Docker image succeeds.
- Prune old GHCR images.

---

### Pulling from Private GHCR
Since the repository is private, you must authenticate your local Docker environment to pull images.

#### 1. Generate a Personal Access Token (PAT)
- Go to **GitHub Settings > Developer settings > Personal access tokens (classic)**.
- Generate a new token with the `read:packages` scope.

#### 2. Authenticate Docker
Run the following command on your server/machine:
```bash
echo YOUR_PAT_TOKEN | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin
```

#### 3. Docker Compose
Use the provided `docker-compose.example.yml` as a template. Once logged in, simply run:
```bash
docker compose pull
docker compose up -d
```

---

### Required GitHub Secrets
To ensure the release workflow functions correctly, the following **Repository Secret** must be added (**Settings > Secrets and variables > Actions**):

| Secret Name | Description | Required Scopes |
| :--- | :--- | :--- |
| `GHCR_PRUNE_TOKEN` | Used by the prune action to delete old images. | `read:packages`, `delete:packages` |

*Note: The default `GITHUB_TOKEN` does not have permissions to delete packages, which is why this manual secret is required for the pruning step.*
