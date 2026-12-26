<div align="center">

# 🚀 ZenPharma Backend

### Cloud-Native Pharmaceutical Management Platform

<p align="center">
  <img src="images/backend_architecture.png" alt="ZenPharma Backend: Java and Node.js microservices on AWS EKS" width="100%">
</p>

**Java 17 · Spring Boot · Node.js · PostgreSQL · Docker · Kubernetes · AWS · GitHub Actions · Argo CD**

</div>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Node.js-22-339933?logo=nodedotjs&logoColor=white" alt="Node.js"/>
  <img src="https://img.shields.io/badge/Docker-Containerization-2496ED?logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/Kubernetes-AWS%20EKS-326CE5?logo=kubernetes&logoColor=white" alt="Kubernetes"/>
  <img src="https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white" alt="GitHub Actions"/>
  <img src="https://img.shields.io/badge/GitOps-Argo%20CD-EF7B4D?logo=argo&logoColor=white" alt="Argo CD"/>
</p>

---

## 📌 Project Overview

ZenPharma is a cloud-native **Medicine Manufacturing Management System** built using a microservices architecture and modern DevOps engineering practices.

The backend provides independent services for authentication, pharmaceutical product management, inventory, supplier operations, manufacturing, quality control, and notifications.

This repository contains the backend application source code, service-specific Dockerfiles, automated tests, and CI/CD workflows.

The project demonstrates the complete software delivery lifecycle, from application development and automated testing to containerization, security scanning, image publishing, and Kubernetes deployment.

## 🏗️ Architecture

ZenPharma follows a microservices architecture with an API Gateway acting as the central entry point for backend requests.

```mermaid
flowchart TB
    Client["Web Frontend / API Client"]
    Gateway["API Gateway<br/>Spring Cloud Gateway"]

    subgraph Backend["ZenPharma Backend Microservices"]
        Auth["Authentication Service"]
        Catalog["Drug Catalog Service"]
        Inventory["Inventory Service"]
        Supplier["Supplier Service"]
        Manufacturing["Manufacturing Service"]
        QC["Quality Control Service"]
        Notification["Notification Service<br/>Node.js"]
    end

    DB[("PostgreSQL")]
    H2[("H2 Database")]

    Client --> Gateway

    Gateway --> Auth
    Gateway --> Catalog
    Gateway --> Inventory
    Gateway --> Supplier
    Gateway --> Manufacturing
    Gateway --> QC
    Gateway --> Notification

    Auth --> DB
    Catalog --> DB
    Inventory --> DB
    Supplier --> DB
    Manufacturing --> DB
    QC --> H2
```

### Architecture principles

- **Microservices:** Separate business capabilities into independently manageable services.
- **API Gateway:** Centralized entry point for API requests.
- **Service isolation:** Each microservice has its own source code and build configuration.
- **Database integration:** PostgreSQL supports the main business services.
- **Containerization:** Docker packages applications into portable container images.
- **Scalability:** Kubernetes provides orchestration and deployment capabilities.
- **Automation:** GitHub Actions automates build, test, and security workflows.

## 🧩 Microservices

The platform consists of eight backend microservices.

| Service               | Technology  | Port | Responsibility                    |
| --------------------- | ----------- | ---: | --------------------------------- |
| API Gateway           | Spring Boot | 8080 | API routing and entry point       |
| Auth Service          | Spring Boot | 8081 | Authentication and authorization  |
| Drug Catalog Service  | Spring Boot | 8082 | Pharmaceutical product management |
| Inventory Service     | Spring Boot | 8083 | Inventory management              |
| Supplier Service      | Spring Boot | 8084 | Supplier management               |
| Manufacturing Service | Spring Boot | 8085 | Manufacturing operations          |
| QC Service            | Spring Boot | 8086 | Quality control                   |
| Notification Service  | Node.js     | 3000 | Notification processing           |

## 🛠️ Technology Stack

| Category               | Technology                    |
| ---------------------- | ----------------------------- |
| Programming Languages  | Java 17, JavaScript           |
| Backend Framework      | Spring Boot                   |
| API Gateway            | Spring Cloud Gateway          |
| Runtime                | Node.js 22                    |
| Build Tool             | Apache Maven                  |
| Database               | PostgreSQL, H2                |
| Testing                | JUnit, Mockito, Jest          |
| Code Coverage          | JaCoCo                        |
| Containerization       | Docker                        |
| Container Registry     | Amazon ECR                    |
| Orchestration          | Kubernetes                    |
| Cloud Platform         | AWS                           |
| Kubernetes Service     | Amazon EKS                    |
| Infrastructure as Code | Terraform                     |
| CI/CD                  | GitHub Actions                |
| AWS Authentication     | GitHub OIDC                   |
| GitOps                 | Argo CD                       |
| Deployment Packaging   | Helm                          |
| Security Scanning      | Trivy, OWASP Dependency-Check |
| Code Quality           | SonarCloud                    |
| Image Signing          | Cosign                        |

## 📂 Repository Structure

```text
backend/
│
├── .github/
│   └── workflows/
│       ├── _java-build.yml
│       ├── api-gateway.yml
│       ├── auth-service.yml
│       ├── drug-catalog-service.yml
│       ├── inventory-service.yml
│       ├── manufacturing-service.yml
│       ├── notification-service.yml
│       ├── qc-service.yml
│       └── supplier-service.yml
│
├── api-gateway/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── auth-service/
├── drug-catalog-service/
├── inventory-service/
├── manufacturing-service/
├── notification-service/
├── qc-service/
├── supplier-service/
│
├── images/
│   └── backend_architecture.png
│
├── .gitignore
└── README.md
```

Each Java service has its own Maven build configuration. The notification service uses Node.js and npm.

## ⚡ Getting Started

### Prerequisites

Install the following tools before running the backend locally:

- Java 17
- Apache Maven
- Node.js 22
- npm
- Docker Desktop
- Git
- PostgreSQL for database-dependent services

### 1. Clone the repository

```bash
git clone https://github.com/MuseDevOps-Labs/backend.git

cd backend
```

### 2. Build a Java microservice

Example: Authentication Service.

```bash
cd auth-service

mvn clean verify
```

### 3. Run a Java microservice

```bash
mvn spring-boot:run
```

Use the relevant service configuration and environment variables before starting database-dependent applications.

### 4. Run the notification service

```bash
cd notification-service

npm ci

npm test

npm start
```

## 🐳 Docker

Each microservice has an independent Dockerfile.

### Build a Java service image

From the repository root:

```bash
docker build \
  -t zenpharma-auth-service:local \
  ./auth-service
```

### Run the container

```bash
docker run -d \
  --name zenpharma-auth-service \
  -p 8081:8081 \
  zenpharma-auth-service:local
```

### Build the notification service

```bash
docker build \
  -t zenpharma-notification-service:local \
  ./notification-service
```

### Run the notification container

```bash
docker run -d \
  --name zenpharma-notification-service \
  -p 3000:3000 \
  zenpharma-notification-service:local
```

## 🔄 CI/CD Pipeline

GitHub Actions automates application validation, testing, security analysis, and container delivery.

The repository uses a reusable Java workflow:

```text
.github/workflows/_java-build.yml
```

### CI/CD workflow

```mermaid
flowchart TD
    A["Developer Push / Pull Request"]
    B["GitHub Actions"]
    C["Java / Maven Build"]
    D["Automated Tests"]
    E["SonarCloud Analysis"]
    F["OWASP Dependency-Check"]
    G["Trivy Security Scan"]
    H["Docker Image Build"]
    I["Cosign Image Signing"]
    J["AWS OIDC Authentication"]
    K["Amazon ECR"]
    L["GitOps Repository"]
    M["Argo CD"]
    N["Amazon EKS"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    G --> H
    H --> I
    I --> J
    J --> K
    K --> L
    L --> M
    M --> N
```

### Pipeline stages

| Stage               | Tool                   | Purpose                            |
| ------------------- | ---------------------- | ---------------------------------- |
| Build               | Maven                  | Compile Java applications          |
| Testing             | JUnit / Mockito / Jest | Validate application behavior      |
| Code Quality        | SonarCloud             | Analyze code quality               |
| Dependency Scanning | OWASP Dependency-Check | Detect vulnerable dependencies     |
| Container Scanning  | Trivy                  | Identify container vulnerabilities |
| Image Build         | Docker                 | Package applications               |
| Image Signing       | Cosign                 | Sign container images              |
| AWS Authentication  | GitHub OIDC            | Authenticate to AWS                |
| Image Publishing    | Amazon ECR             | Store container images             |
| Continuous Delivery | Argo CD                | Synchronize Kubernetes deployments |

Actual publishing and deployment depend on the relevant workflow configuration, permissions, and deployment conditions.

## ☁️ AWS Container Registry

Amazon Elastic Container Registry (ECR) stores the Docker images for the backend microservices.

The project uses Git commit-based image tags:

```text
sha-<commit-sha>
```

Example:

```text
sha-f6bfdd8
```

Example ECR image reference:

```text
< AWS_ACCOUNT_ID >.dkr.ecr.eu-north-1.amazonaws.com/auth-service:sha-<commit-sha>
```

AWS authentication uses GitHub Actions OpenID Connect (OIDC), avoiding the need for long-lived AWS access keys in CI/CD workflows.

**AWS Region:** `eu-north-1`

## ☸️ Kubernetes & Amazon EKS

The backend services are designed for Kubernetes deployment on Amazon EKS.

| Component             | Configuration |
| --------------------- | ------------- |
| Cloud Provider        | AWS           |
| Kubernetes Platform   | Amazon EKS    |
| Region                | eu-north-1    |
| Development Namespace | dev           |
| Container Registry    | Amazon ECR    |
| Deployment Packaging  | Helm          |
| Continuous Delivery   | Argo CD       |

### Useful Kubernetes commands

List backend pods:

```bash
kubectl get pods -n dev
```

List deployments:

```bash
kubectl get deployments -n dev
```

List services:

```bash
kubectl get services -n dev
```

Inspect application logs:

```bash
kubectl logs -n dev deployment/auth-service
```

List Argo CD applications:

```bash
kubectl get applications -n argocd
```

These commands assume the cluster is available and your Kubernetes context is correctly configured.

## 🔁 GitOps Integration

The backend repository is responsible for application development and CI/CD.

The separate GitOps repository manages Kubernetes application deployment configuration.

**GitOps Repository:**

https://github.com/MuseDevOps-Labs/gitops

### Deployment process

1. Developers push application changes to the backend repository.
2. GitHub Actions executes the relevant CI/CD workflow.
3. Application tests and security checks are performed.
4. Docker images are built and published to Amazon ECR when publishing is enabled.
5. The intended image version is reflected in the GitOps configuration.
6. Argo CD monitors the GitOps repository.
7. Helm renders the Kubernetes manifests.
8. Argo CD reconciles the desired state on Amazon EKS.

Git remains the source of truth for deployment configuration.

## 🔐 Security & DevSecOps

Security is integrated into the application delivery lifecycle.

### Implemented security tooling

- **GitHub OIDC:** Short-lived AWS authentication for GitHub Actions.
- **IAM:** Identity and permission management for AWS resources.
- **Trivy:** Container vulnerability scanning.
- **OWASP Dependency-Check:** Dependency vulnerability analysis.
- **SonarCloud:** Static code quality analysis.
- **Cosign:** Container image signing.

### Security principles

- Avoid storing AWS access keys in source code.
- Never commit database credentials or application secrets.
- Use least-privilege IAM permissions.
- Scan application dependencies and container images.
- Keep production configuration separate from development configuration.
- Use controlled deployment permissions.

## 🌿 Development Workflow

The project uses branches to organize development and integration.

| Branch       | Purpose                     |
| ------------ | --------------------------- |
| `feat-*`     | New features                |
| `fix-*`      | Bug fixes                   |
| `chore-*`    | Maintenance                 |
| `develop`    | Development and integration |
| `release/**` | Release preparation         |
| `main`       | Stable branch               |

Pull requests provide a review and validation point before changes are merged.

## 🌐 ZenPharma Project Ecosystem

ZenPharma is organized into separate repositories with clearly defined responsibilities.

| Repository                                            | Responsibility                                    |
| ----------------------------------------------------- | ------------------------------------------------- |
| [Backend](https://github.com/MuseDevOps-Labs/backend) | Backend microservices and CI/CD                   |
| [GitOps](https://github.com/MuseDevOps-Labs/gitops)   | Helm charts, Kubernetes configuration and Argo CD |

The frontend and infrastructure repositories are maintained separately as part of the wider ZenPharma platform.

## 🎯 Project Objectives

This project demonstrates practical experience in:

- Microservices architecture.
- Java and Spring Boot development.
- Node.js application development.
- REST API design and gateway routing.
- PostgreSQL integration.
- Docker containerization.
- Automated testing and code quality.
- DevSecOps and vulnerability scanning.
- GitHub Actions CI/CD.
- AWS IAM and GitHub OIDC.
- Amazon ECR and Amazon EKS.
- Kubernetes orchestration.
- Helm-based deployments.
- GitOps with Argo CD.
- Infrastructure automation with Terraform.

---

## 👨‍💻 Project

**ZenPharma — Medicine Manufacturing Management System**

Developed as a cloud-native engineering project demonstrating modern backend development, AWS DevOps, Platform Engineering, and DevSecOps practices.

**Building a healthier tomorrow with cloud-native engineering.**
