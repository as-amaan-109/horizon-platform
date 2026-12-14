# Horizon Platform

A career guidance and learning platform designed to help learners
explore career paths, build skills, access learning resources, and
evaluate their progress.

> **Project status:** Initial repository setup / development in
> progress. Features and architecture described here are planned and may
> change as implementation proceeds.

## Planned Technology Stack

### Frontend

-   Next.js (App Router), React, TypeScript
-   Tailwind CSS, shadcn/ui, Lucide React, Framer Motion
-   TanStack Query, React Hook Form, Zod, Axios
-   Redux Toolkit (only if required for complex global client state)

### Backend

-   Java 21, Spring Boot, Spring MVC, Spring Security
-   Spring Data JPA, Hibernate
-   Microservices architecture, REST APIs, Spring Cloud Gateway
-   JWT authentication, OAuth 2.0 / OpenID Connect

### Data and Infrastructure

-   PostgreSQL, Flyway
-   Redis (optional, for caching/session-related data)
-   Docker, Docker Compose
-   AWS (planned infrastructure/deployment)
-   GitHub Actions (planned CI/CD)

### Testing

-   JUnit, Mockito, Testcontainers
-   Vitest, Playwright, Postman

## Suggested Repository Structure

``` text
horizon-platform/
├── frontend/
│   └── README.md
├── backend/
│   └── README.md
├── infrastructure/
│   └── README.md
├── docs/
│   └── architecture/
├── .github/
│   └── workflows/
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Prerequisites

Install these tools before starting development:

-   Git
-   Node.js LTS (includes npm)
-   Java Development Kit (JDK) 21
-   Visual Studio Code and/or IntelliJ IDEA
-   Docker Desktop with WSL 2 on Windows
-   Postman (recommended)

Official downloads: - [Git](https://git-scm.com/downloads) -
[Node.js](https://nodejs.org/en/download/) - [Eclipse Temurin JDK
21](https://adoptium.net/temurin/releases/?version=21) - [Visual Studio
Code](https://code.visualstudio.com/download) - [IntelliJ
IDEA](https://www.jetbrains.com/idea/download/) - [Docker
Desktop](https://www.docker.com/products/docker-desktop/) -
[Postman](https://www.postman.com/downloads/)

## Getting Started

### 1. Clone the repository

Replace `YOUR_USERNAME` with your GitHub username.

``` bash
git clone https://github.com/YOUR_USERNAME/horizon-platform.git
cd horizon-platform
```

### 2. Configure environment variables

Create local environment files from example files when they are added:

``` bash
cp .env.example .env
```

On Windows PowerShell:

``` powershell
Copy-Item .env.example .env
```

Never commit real passwords, API keys, JWT secrets, cloud credentials,
or production connection strings. Keep `.env` files out of Git and
commit only safe `.env.example` templates.

### 3. Start infrastructure services

After the root `docker-compose.yml` has been created and configured:

``` bash
docker compose up -d
docker compose ps
```

### 4. Run the frontend

After the Next.js application has been created inside `frontend/`:

``` bash
cd frontend
npm install
npm run dev
```

Open http://localhost:3000.

### 5. Run the backend

After the Spring Boot Maven application has been created inside
`backend/`, use its Maven Wrapper if available.

Windows:

``` powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

``` bash
./mvnw spring-boot:run
```

If the backend is split into multiple services, run each service from
its own directory and follow that service's README.

## Development Guidelines

-   Keep frontend and backend responsibilities clearly separated.
-   Document API contracts before integrating frontend features.
-   Validate incoming data on the backend; frontend validation is not a
    security boundary.
-   Use database migrations for schema changes.
-   Keep credentials and secrets out of source control.
-   Add automated tests for important business logic and API behavior.
-   Update documentation when setup steps, APIs, or architecture change.
-   Prefer small, focused commits with clear messages.

## Git Workflow

``` bash
git status
git add .
git commit -m "feat: describe your change"
git push
```

Suggested commit prefixes: - `feat:` new functionality - `fix:` bug
fixes - `docs:` documentation changes - `refactor:` code restructuring
without behavior changes - `test:` tests - `chore:` tooling and
maintenance

## Roadmap

-   [ ] Create the repository and initial project structure
-   [ ] Set up the frontend application
-   [ ] Set up Java 21 and Spring Boot backend
-   [ ] Define service boundaries and API contracts
-   [ ] Configure PostgreSQL and database migrations
-   [ ] Add authentication and authorization
-   [ ] Implement career guidance and learning workflows
-   [ ] Add automated tests
-   [ ] Add Docker-based local development
-   [ ] Configure CI/CD with GitHub Actions
-   [ ] Prepare AWS deployment

## Contributing

This project is under active development. For now, create a branch for
each change and submit a pull request with a clear description and
relevant test results.

## License

License details have not yet been selected. Add the appropriate license
before distributing or accepting external contributions.
