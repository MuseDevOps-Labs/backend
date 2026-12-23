# ZenPharma Backend

**Java 17 | Spring Boot | Node.js | PostgreSQL | Docker | Kubernetes | AWS EKS | GitHub Actions | Argo CD**

![ZenPharma Backend Architecture](./images/backend_architecture.png)

## Project Overview

ZenPharma is a cloud-native pharmaceutical management platform built using a microservices architecture and modern DevOps practices.

This repository contains the backend microservices and their CI/CD pipelines. It demonstrates how to develop, test, build, scan, containerize, and deploy backend services using AWS, Docker, Kubernetes, GitHub Actions, and GitOps.

The backend consists of **seven Java-based microservices and one Node.js notification service**.

## Key Features

- Microservices-based backend architecture.
- RESTful APIs built with Spring Boot.
- Node.js notification service.
- PostgreSQL database integration.
- Automated builds and tests with GitHub Actions.
- Multi-stage Docker containerization.
- Container image scanning with Trivy.
- Dependency vulnerability scanning with OWASP Dependency-Check.
- Code quality analysis with SonarCloud.
- Container image signing with Cosign.
- AWS authentication using GitHub Actions OIDC.
- Container image management using Amazon ECR.
- Kubernetes deployment on Amazon EKS.
- GitOps-based continuous deployment with Argo CD.

## Microservices

| Service               | Technology  | Port | Responsibility                    |
| --------------------- | ----------- | ---: | --------------------------------- |
| api-gateway           | Spring Boot | 8080 | API routing and entry point       |
| auth-service          | Spring Boot | 8081 | Authentication and authorization  |
| drug-catalog-service  | Spring Boot | 8082 | Pharmaceutical product management |
| inventory-service     | Spring Boot | 8083 | Inventory management              |
| supplier-service      | Spring Boot | 8084 | Supplier management               |
| manufacturing-service | Spring Boot | 8085 | Manufacturing management          |
| qc-service            | Spring Boot | 8086 | Quality control                   |
| notification-service  | Node.js     | 3000 | Notifications                     |

## Technology Stack

| Category               | Technology                    |
| ---------------------- | ----------------------------- |
| Backend Framework      | Spring Boot                   |
| Programming Languages  | Java 17, JavaScript           |
| Runtime                | Node.js 22                    |
| API Gateway            | Spring Cloud Gateway          |
| Database               | PostgreSQL, H2                |
| Build Tool             | Maven                         |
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

## Architecture

The backend follows a microservices architecture.

**Developer → GitHub → GitHub Actions → Docker → Security Scanning → Amazon ECR → GitOps → Argo CD → AWS EKS**

1. Developers push code changes to GitHub.
2. GitHub Actions starts the CI/CD pipeline.
3. Java services are built using Maven, and the Node.js service is validated using its configured workflow.
4. Automated tests and code quality checks are executed.
5. Dependency and container security scans are performed.
6. Docker images are built and tagged with the Git commit SHA.
7. GitHub Actions authenticates to AWS using OIDC.
8. Container images are pushed to Amazon ECR.
9. The GitOps repository is updated with the new image tag.
10. Argo CD detects the GitOps changes and synchronizes the Kubernetes deployments on Amazon EKS.

## Repository Structure

```text
backend/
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
├── auth-service/
├── drug-catalog-service/
├── inventory-service/
├── manufacturing-service/
├── notification-service/
├── qc-service/
├── supplier-service/
│
├── docs/
├── images/
├── .gitignore
└── README.md
```

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/MuseDevOps-Labs/backend.git
cd backend
```

### 2. Build a Java microservice

Example using the authentication service:

```bash
cd auth-service
mvn clean package
```

### 3. Run a Java microservice

```bash
mvn spring-boot:run
```

### 4. Run the notification service

```bash
cd ../notification-service
npm install
npm start
```

Use each service's configuration and environment variables when running it locally.

## Docker

### Build a Java service image

From the relevant service directory:

```bash
docker build -t zenpharma-auth-service .
```

### Run the container

```bash
docker run -d \
  --name zenpharma-auth-service \
  -p 8081:8081 \
  zenpharma-auth-service
```

### Build the notification service

```bash
cd notification-service
docker build -t zenpharma-notification-service .
```

### Run the notification container

```bash
docker run -d \
  --name zenpharma-notification-service \
  -p 3000:3000 \
  zenpharma-notification-service
```

## CI/CD Pipeline

The backend uses GitHub Actions to automate application validation, testing, security checks, and container image publishing.

The reusable Java build workflow is located at:

```text
.github/workflows/_java-build.yml
```

The configured pipeline includes:

1. Source code checkout.
2. Java and Maven setup.
3. Application compilation.
4. Unit and integration testing.
5. Code coverage reporting.
6. SonarCloud code quality analysis.
7. OWASP Dependency-Check.
8. Trivy security scanning.
9. Docker image build.
10. Container image signing using Cosign.
11. AWS authentication through GitHub Actions OIDC.
12. Amazon ECR image publishing.
13. GitOps repository update.

### Container Image Tagging

Images use Git commit-based tags:

```text
sha-<commit-sha>
```

Example:

```text
sha-f6bfdd8
```

### AWS Container Registry

The backend service images are stored in Amazon ECR.

AWS Region:

```text
eu-north-1
```

AWS account:

```text
426197263065
```

Example ECR image:

```text
426197263065.dkr.ecr.eu-north-1.amazonaws.com/auth-service:sha-<commit-sha>
```

AWS authentication uses GitHub OIDC federation instead of long-lived AWS access keys.

## Kubernetes Deployment

The backend microservices are deployed to Amazon EKS.

| Configuration         | Value              |
| --------------------- | ------------------ |
| AWS Region            | eu-north-1         |
| EKS Cluster           | pharma-dev-cluster |
| Kubernetes Namespace  | dev                |
| Container Registry    | Amazon ECR         |
| Deployment Management | Helm               |
| Continuous Delivery   | Argo CD            |

### Verify Kubernetes resources

```bash
kubectl get pods -n dev
```

```bash
kubectl get deployments -n dev
```

```bash
kubectl get services -n dev
```

### Check application logs

```bash
kubectl logs -n dev deployment/auth-service
```

### Check Argo CD applications

```bash
kubectl get applications -n argocd
```

Expected deployment state:

```text
Sync Status: Synced
Health Status: Healthy
```

## GitOps Integration

The backend deployment configuration is maintained in a separate GitOps repository.

**GitOps Repository:**

https://github.com/MuseDevOps-Labs/gitops

The deployment workflow uses:

- Argo CD for continuous delivery.
- Helm for Kubernetes application configuration.
- Environment-specific deployment values.
- Git as the source of truth.
- Automated image tag updates from CI/CD.

## ZenPharma Ecosystem

ZenPharma is organized into separate repositories:

| Repository                                          | Responsibility                                  |
| --------------------------------------------------- | ----------------------------------------------- |
| backend                                             | Backend microservices and CI/CD                 |
| [gitops](https://github.com/MuseDevOps-Labs/gitops) | Kubernetes and Argo CD deployment configuration |
| Infrastructure repository                           | Terraform and AWS infrastructure                |
| Frontend repository                                 | React frontend application                      |

## Security Practices

- AWS authentication using GitHub Actions OIDC.
- No long-lived AWS access keys in CI/CD.
- Dependency vulnerability scanning.
- Container image scanning with Trivy.
- Container image signing with Cosign.
- Code quality analysis with SonarCloud.
- Kubernetes secrets managed through AWS Secrets Manager and External Secrets Operator.
- Private database networking.
- GitOps-based deployment management.

## Project Goal

The goal of ZenPharma is to demonstrate practical AWS DevOps and Platform Engineering skills through a cloud-native microservices application.

The project brings together:

- Microservices architecture.
- Infrastructure as Code with Terraform.
- Docker containerization.
- Kubernetes orchestration.
- AWS cloud infrastructure.
- Automated CI/CD pipelines.
- GitOps continuous delivery.
- DevSecOps and container security.
- Monitoring and application health checks.

---

**Building a healthier tomorrow with ZenPharma.**
