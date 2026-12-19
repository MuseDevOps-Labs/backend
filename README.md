# zen-pharma-backend

Backend microservices monorepo for the Zen Pharma platform. It contains seven Java 17 services and one Node.js service, deployed to AWS EKS via GitOps (ArgoCD).

> **Companion repos:**
> - [`zen-infra`](https://github.com/your-github-username/zen-infra) — Terraform for AWS infrastructure (EKS, RDS, ECR, IAM)
> - [`zen-pharma-frontend`](https://github.com/your-github-username/zen-pharma-frontend) — React frontend
> - [`zen-gitops`](https://github.com/your-github-username/zen-gitops) — ArgoCD apps + Helm values

---

## Services

| Service | Description | Port | DB |
|---|---|---|---|
| `api-gateway` | Spring Cloud Gateway — routes all external traffic | 8080 | No |
| `auth-service` | JWT authentication and user management | 8081 | PostgreSQL |
| `drug-catalog-service` | Drug catalogue — search, categories, formulary | 8082 | PostgreSQL |
| `inventory-service` | Stock levels, replenishment, batch tracking | 8083 | PostgreSQL |
| `manufacturing-service` | Production orders and batch manufacturing | 8085 | PostgreSQL |
| `qc-service` | Quality-control inspections | 8086 | H2 |
| `supplier-service` | Supplier management and purchase orders | 8084 | PostgreSQL |
| `notification-service` | Email/SMS notifications (Node.js 22 / Express) | 3000 | No |

---

## Repository Structure

```
zen-pharma-backend/
├── api-gateway/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── auth-service/
│   └── ...
├── drug-catalog-service/
│   └── ...
├── inventory-service/
│   └── ...
├── manufacturing-service/
│   └── ...
├── qc-service/
│   └── ...
├── notification-service/          ← Node.js (not Java)
│   └── ...
├── supplier-service/
│   └── ...
└── .github/
    └── workflows/
        ├── _java-build.yml        ← Reusable: full Java CI pipeline
        ├── _java-pr-check.yml     ← Reusable: lightweight PR check
        ├── _node-build.yml        ← Reusable: full Node.js CI pipeline
        ├── _node-pr-check.yml     ← Reusable: lightweight Node PR check
        ├── ci-<service>.yml       ← Full build + DEV deploy (8 files)
        ├── ci-pr-<service>.yml    ← Feature branch check (8 files)
        ├── ci-pr-java-security.yml ← One sequential OWASP scan for all Java services
        ├── promote-qa.yml         ← Manual QA promotion
        └── promote-prod.yml       ← Manual PROD promotion trigger
```

---

## CI Pipeline Overview

Every push to `develop` or `release/**` runs the full pipeline for the changed service:

Java services run Maven verify, optional SonarCloud analysis, and blocking OWASP Dependency-Check (CVSS >= 7). Database-backed services use an isolated PostgreSQL sidecar; qc-service uses its configured in-memory H2 database. Images are built, scanned by Trivy for HIGH/CRITICAL findings, pushed to ECR with a `sha-<7chars>` tag, signed with keyless Cosign, then promoted to DEV through the GitOps values file.

The notification service runs `npm ci`, ESLint, Jest, `npm audit` (HIGH and above), Docker build, Trivy, ECR push, and Cosign signing. Feature branch pushes and pull requests run service checks without building or pushing images. Java Dependency-Check runs once per pull request and scans all seven Java services sequentially, avoiding concurrent NVD updates. SonarCloud is skipped when `SONAR_TOKEN` is not configured.

QA promotion is started manually with `promote-qa.yml` and opens a GitOps pull request using the image tag currently in DEV. PROD promotion is also manual and copies the tag from QA; ArgoCD production sync remains manual.

**Authentication to AWS:** GitHub OIDC (no `AWS_ACCESS_KEY_ID` stored as a secret).

See [`zen-infra/docs/CICD-IMPLEMENTATION.md`](https://github.com/your-github-username/zen-infra/blob/main/docs/CICD-IMPLEMENTATION.md) for full architecture details.

---

## Branching Strategy

| Branch | Purpose | CI |
|---|---|---|
| `feat-*`, `fix-*`, `chore-*` | Feature development | Lightweight service checks |
| `develop` | Integration branch | Full pipeline + DEV deploy |
| `release/**` | Sprint release / hotfix | Full pipeline + DEV deploy |
| `main` | Stable / matches production | No service workflow trigger configured |

PROD is promoted manually via `promote-prod.yml` (workflow_dispatch with service dropdown).

---

## Local Development

### Prerequisites
- Java 17 (`sdk install java 17-tem`)
- Maven 3.9+
- Docker Desktop
- PostgreSQL 15 (for DB services)

### Run a service locally

```bash
# Auth service example
cd auth-service

# Start PostgreSQL (Docker)
docker run -d --name pharma-db \
  -e POSTGRES_DB=pharma \
  -e POSTGRES_USER=pharma \
  -e POSTGRES_PASSWORD=pharma \
  -p 5432:5432 postgres:15-alpine

# Set environment variables
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pharma
export SPRING_DATASOURCE_USERNAME=pharma
export SPRING_DATASOURCE_PASSWORD=pharma
export DB_PASSWORD=pharma
export JWT_SECRET=local-dev-secret

# Run
mvn spring-boot:run
```

### Run tests

```bash
cd auth-service
mvn clean verify                  # compile, run tests, and produce JaCoCo coverage
```

### Build Docker image locally

```bash
cd auth-service
docker build -t auth-service:local .
docker run -p 8081:8081 auth-service:local
```

---

## Required GitHub Secrets

Set in **Settings → Secrets and variables → Actions**:

| Secret | Description |
|---|---|
| `GITOPS_TOKEN` | GitHub token with `contents: write` and `pull requests: write` on the GitOps repository |
| `NVD_API_KEY` | Required NIST NVD API key for the Java OWASP Dependency-Check scan |
| `SONAR_TOKEN` | SonarCloud token (optional; enables SonarCloud analysis) |

| Variable | Value |
|---|---|
| `AWS_ROLE_ARN` | IAM role ARN trusted for this repository's GitHub OIDC subject |
| `GITOPS_REPO` | GitOps repository in `owner/repo` format |
| `SONAR_ORG` | SonarCloud organization key |
| `SONAR_PROJECT_KEY_BACKEND` | SonarCloud project key |

---

## Full Deployment Guide

See [`zen-infra/docs/FULL-DEPLOYMENT-GUIDE.md`](https://github.com/your-github-username/zen-infra/blob/main/docs/FULL-DEPLOYMENT-GUIDE.md) for the complete 4-stage deployment:
1. Provision infrastructure (Terraform via GitHub Actions in zen-infra)
2. Install K8s prerequisites (scripts in zen-infra)
3. CI pipeline (this repo — auto-triggered on push to develop)
4. ArgoCD CD (zen-gitops — ArgoCD watches this after step 2 setup)
