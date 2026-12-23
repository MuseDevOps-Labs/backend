# 💊 ZenPharma Backend

<p align="center">
  <strong>Enterprise-style pharmaceutical management platform powered by cloud-native microservices.</strong>
</p>

<p align="center">
  <img src="docs/assets/zen-pharma.png" alt="ZenPharma Platform " width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring%20Boot-Microservices-6DB33F?logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Node.js-22-339933?logo=nodedotjs" alt="Node.js">
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker" alt="Docker">
  <img src="https://img.shields.io/badge/Kubernetes-AWS%20EKS-326CE5?logo=kubernetes" alt="Kubernetes">
  <img src="https://img.shields.io/badge/Terraform-Infrastructure-844FBA?logo=terraform" alt="Terraform">
  <img src="https://img.shields.io/badge/Argo%20CD-GitOps-EF7B4D?logo=argo" alt="Argo CD">
  <img src="https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=githubactions" alt="GitHub Actions">
</p>

---

## 🚀 Overview

ZenPharma is a cloud-native pharmaceutical management platform built using a microservices architecture.

This repository contains **Eight Java 17 microservices and one Node.js notification service**, designed to support pharmaceutical operations through independently deployable services.

The platform uses AWS infrastructure, containerization, automated CI/CD pipelines and GitOps-based deployment to Amazon EKS.

### Key Engineering Features

- Microservices architecture with Spring Boot and Node.js.
- API Gateway for centralized application routing.
- JWT-based authentication.
- PostgreSQL database integration.
- Docker containerization.
- Infrastructure as Code with Terraform.
- AWS EKS for Kubernetes orchestration.
- Amazon ECR for container image storage.
- GitHub Actions for automated CI/CD.
- Argo CD for GitOps continuous delivery.
- Trivy security scanning and Cosign image signing.

---

## 🏗️ Architecture

```text
                  FRONTEND
                      |
                      v
               API GATEWAY
                      |
       +--------------+--------------+
       |       |       |       |      |
       v       v       v       v      v
      AUTH   DRUG   INVENTORY  QC  SUPPLIER
       |    CATALOG     |       |      |
       |       |        |       |      |
       +-------+--------+-------+------+
                      |
                  PostgreSQL

             MANUFACTURING SERVICE
                      |
               NOTIFICATION SERVICE
                 (Node.js)
```

### Cloud Infrastructure & Deployment

```text
              GitHub Repository
                      |
                      v
               GitHub Actions
                      |
            Build / Test / Security
                      |
                      v
                  Docker
                      |
                      v
                Amazon ECR
                      |
                GitOps Update
                      |
                      v
                  Argo CD
                      |
                      v
                 Amazon EKS
                      |
             ZenPharma Microservices
```

---

## 📦 Microservices

| Service                 | Description                         | Port | Database   |
| ----------------------- | ----------------------------------- | ---: | ---------- |
| `api-gateway`           | Centralized API routing             | 8080 | No         |
| `auth-service`          | Authentication and user management  | 8081 | PostgreSQL |
| `drug-catalog-service`  | Drug catalogue and search           | 8082 | PostgreSQL |
| `inventory-service`     | Inventory and batch tracking        | 8083 | PostgreSQL |
| `supplier-service`      | Suppliers and purchase orders       | 8084 | PostgreSQL |
| `manufacturing-service` | Production and manufacturing orders | 8085 | PostgreSQL |
| `qc-service`            | Quality-control inspections         | 8086 | H2         |
| `notification-service`  | Email and SMS notifications         | 3000 | No         |

---

## 🛠️ Technology Stack

| Category               | Technologies                          |
| ---------------------- | ------------------------------------- |
| Backend                | Java 17, Spring Boot                  |
| API Gateway            | Spring Cloud Gateway                  |
| Notification           | Node.js 22, Express                   |
| Database               | PostgreSQL, H2                        |
| Containers             | Docker                                |
| Orchestration          | Kubernetes, Amazon EKS                |
| Cloud                  | AWS                                   |
| Container Registry     | Amazon ECR                            |
| Infrastructure as Code | Terraform                             |
| CI/CD                  | GitHub Actions                        |
| GitOps                 | Argo CD                               |
| Deployment Packaging   | Helm                                  |
| Security               | Trivy, OWASP Dependency-Check, Cosign |
| Code Quality           | SonarCloud                            |
| Testing                | JUnit, Mockito, Jest, JaCoCo          |

---

## 📁 Repository Structure

```text
backend/
│
├── api-gateway/
├── auth-service/
├── drug-catalog-service/
├── inventory-service/
├── manufacturing-service/
├── notification-service/
├── qc-service/
├── supplier-service/
│
└── .github/
    └── workflows/
        ├── _java-build.yml
        ├── _java-pr-check.yml
        ├── _node-build.yml
        ├── _node-pr-check.yml
        ├── ci-<service>.yml
        ├── ci-pr-<service>.yml
        ├── ci-pr-java-security.yml
        ├── promote-qa.yml
        └── promote-prod.yml
```

---

## ⚙️ CI/CD Pipeline

GitHub Actions automates the build, testing, security scanning and deployment processes.

### Java Microservices

1. Checkout source code.
2. Set up Java 17 and Maven.
3. Run Maven verification and tests.
4. Perform optional SonarCloud analysis.
5. Run OWASP Dependency-Check (CVSS 7+).
6. Build Docker image.
7. Scan the image using Trivy.
8. Push the image to Amazon ECR.
9. Sign the image using keyless Cosign.
10. Update the DEV GitOps image tag.

### Node.js Notification Service

1. Install dependencies using `npm ci`.
2. Run ESLint.
3. Execute Jest tests.
4. Run `npm audit`.
5. Build Docker image.
6. Scan using Trivy.
7. Push to Amazon ECR.
8. Sign using Cosign.

### AWS Authentication

GitHub Actions uses **AWS IAM OIDC federation** to authenticate with AWS without storing long-lived AWS access keys in GitHub Secrets.

### Image Tagging

Images use commit-based tags:

```text
sha-<7-character-commit-hash>
```

---

## 🌿 Branching Strategy

| Branch       | Purpose                  | Pipeline                               |
| ------------ | ------------------------ | -------------------------------------- |
| `feat-*`     | Feature development      | Lightweight checks                     |
| `fix-*`      | Bug fixes                | Lightweight checks                     |
| `chore-*`    | Maintenance              | Lightweight checks                     |
| `develop`    | Integration and DEV      | Full CI/CD                             |
| `release/**` | Release and hotfix       | Full CI/CD                             |
| `main`       | Stable production branch | No service workflow trigger configured |

### Environment Promotion

- **DEV:** Automated deployment through GitOps.
- **QA:** Manual promotion through GitHub Actions.
- **PROD:** Manual promotion from QA; Argo CD production sync remains manual.

---

## 💻 Local Development

### Prerequisites

- Java 17
- Maven 3.9+
- Docker Desktop
- PostgreSQL 15+
- Node.js 22 (for notification service)

### Run a Java Microservice

Example using `auth-service`:

```bash
cd auth-service

mvn clean verify
```

### Start PostgreSQL

```bash
docker run -d \
  --name pharma-db \
  -e POSTGRES_DB=pharma \
  -e POSTGRES_USER=pharma \
  -e POSTGRES_PASSWORD=pharma \
  -p 5432:5432 \
  postgres:15-alpine
```

### Configure Environment Variables

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pharma
export SPRING_DATASOURCE_USERNAME=pharma
export SPRING_DATASOURCE_PASSWORD=pharma
export DB_PASSWORD=pharma
export JWT_SECRET=local-dev-secret
```

Use disposable local credentials only. Never commit production credentials or secrets.

### Run the Application

```bash
mvn spring-boot:run
```

### Run Tests

```bash
mvn clean verify
```

### Build Docker Image

```bash
docker build -t auth-service:local .
```

### Run Docker Container

```bash
docker run -p 8081:8081 auth-service:local
```

---

## 🔐 GitHub Actions Configuration

Configure the following under:

**GitHub → Settings → Secrets and variables → Actions**

### Secrets

| Secret         | Description                                           |
| -------------- | ----------------------------------------------------- |
| `GITOPS_TOKEN` | Token for GitOps repository updates and pull requests |
| `NVD_API_KEY`  | NIST NVD API key                                      |
| `SONAR_TOKEN`  | Optional SonarCloud authentication                    |

### Variables

| Variable                    | Description                            |
| --------------------------- | -------------------------------------- |
| `AWS_ROLE_ARN`              | GitHub OIDC IAM role ARN               |
| `GITOPS_REPO`               | GitOps repository in owner/repo format |
| `SONAR_ORG`                 | SonarCloud organization                |
| `SONAR_PROJECT_KEY_BACKEND` | SonarCloud project key                 |

---

## 🚀 Deployment

The complete deployment follows four stages:

**Stage 1 — Infrastructure**

Terraform provisions AWS infrastructure, including EKS, VPC, RDS, ECR and IAM.

**Stage 2 — Kubernetes Prerequisites**

Install and configure the required Kubernetes components and deployment dependencies.

**Stage 3 — Continuous Integration**

GitHub Actions builds, tests, scans, signs and publishes application images.

**Stage 4 — Continuous Delivery**

Argo CD monitors the GitOps repository and reconciles Kubernetes resources using Helm.

---

## 🔗 Companion Repositories

| Repository                                                                         | Purpose                          |
| ---------------------------------------------------------------------------------- | -------------------------------- |
| [zen-infra](https://github.com/your-github-username/zen-infra)                     | Terraform and AWS infrastructure |
| [zen-pharma-frontend](https://github.com/your-github-username/zen-pharma-frontend) | React frontend                   |
| [zen-gitops](https://github.com/MuseDevOps-Labs/gitops)                            | Kubernetes GitOps and Argo CD    |

_Replace the two placeholder repository links with their confirmed GitHub URLs._

---

## 🎯 Project Goals

ZenPharma demonstrates practical implementation of:

- Cloud-native application architecture.
- Microservices development and integration.
- AWS infrastructure automation.
- Kubernetes deployment and orchestration.
- Secure CI/CD pipeline implementation.
- Container security and image signing.
- GitOps continuous delivery.
- Environment promotion and release management.

---

<p align="center">
  <strong>ZenPharma — Cloud-Native Pharmaceutical Management Platform</strong>
  <br>
  Built with Java, Spring Boot, Node.js, Docker, Kubernetes and AWS.
</p>
